package com.example.parking_management.cuenta.casosdeuso;

import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.CargoRepetidoException;
import com.example.parking_management.cuenta.dominio.ClienteDelCuaderno;
import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.Cuaderno;
import com.example.parking_management.cuenta.dominio.EstadoDeCuenta;
import com.example.parking_management.cuenta.dominio.GeneradorDeCargos;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.Pago;
import com.example.parking_management.cuenta.dominio.PagoNoPermitidoException;
import com.example.parking_management.cuenta.dominio.PagoNuevo;
import com.example.parking_management.cuenta.dominio.Recaudado;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.RepositorioDePagos;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.cuenta.dominio.SeriePrecios;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// Cuenta de un cliente y cuaderno de todos: antes de leerlos genera los cargos que se omitieron hasta hoy, sin depender
// de que el servidor haya estado despierto (RF-05, RN-14, CD-22), y calcula qué cubren los pagos y el saldo (RN-06,
// RN-07). Registra y anula pagos y mensualidades (RN-10), suma lo recaudado del mes (RF-27) y lee y pone la fecha de
// inicio (D58(8)). No sabe de HTTP ni de permisos.
@Service
public class LibroDeCuenta {

    // Lo válido y, aparte, lo anulado con quién, cuándo y por qué (RF-07, RF-25, D61(4)).
    public record Cuenta(Optional<LocalDate> cuentaDesde, List<MotoACobrar> motos,
                         List<EstadoDeCuenta.CargoCubierto> cargos, List<Pago> pagos, BigDecimal saldo,
                         List<Cargo> cargosAnulados, List<Pago> pagosAnulados) {
    }

    // El cuaderno con la fecha de inicio, que sin valor la pantalla avisa (CD-29), y el umbral N (RF-38).
    public record CuadernoDigital(Optional<LocalDate> cuentaDesde, int umbral, Cuaderno cuaderno) {
    }

    private final RepositorioDeCargos cargos;
    private final RepositorioDePrecios precios;
    private final RepositorioDePagos pagos;
    private final GeneradorDeCargos generador;
    private final Clock reloj;

    public LibroDeCuenta(RepositorioDeCargos cargos, RepositorioDePrecios precios, RepositorioDePagos pagos,
                         Clock reloj) {
        this.cargos = cargos;
        this.precios = precios;
        this.pagos = pagos;
        this.generador = new GeneradorDeCargos(reloj);
        this.reloj = reloj;
    }

    // Sin @Transactional a propósito: guardar los cargos va en su propia transacción y, si choca con otra petición,
    // se relee en una nueva (RNF-25).
    public Cuenta cuentaDe(Long idCliente) {
        if (!cargos.existeElCliente(idCliente)) {
            throw new NoEncontradoException("No existe ese cliente.");
        }
        try {
            generarLosOmitidos(idCliente);
        } catch (CargoRepetidoException choque) {
            generarLosOmitidos(idCliente);
        }
        List<Pago> delCliente = pagos.pagosDelCliente(idCliente);
        List<Cargo> cargosDelCliente = cargos.cargosDelCliente(idCliente);
        EstadoDeCuenta estado = EstadoDeCuenta.de(cargosDelCliente, delCliente, LocalDate.now(reloj));
        return new Cuenta(cargos.cuentaDesde(), cargos.motosDelCliente(idCliente), estado.cargos(),
                delCliente.stream().filter(p -> !p.anulado()).toList(), estado.saldo(),
                cargosDelCliente.stream().filter(Cargo::anulado).toList(),
                delCliente.stream().filter(Pago::anulado).toList());
    }

    // D58(10): fecha de hoy o pasada, en Bogotá; quien recibió y el canal, activos (D59). Un cliente de baja también
    // paga lo que debe. Devuelve la cuenta ya con el pago.
    public Cuenta registrarPago(PagoNuevo pago) {
        if (!cargos.existeElCliente(pago.idCliente())) {
            throw new NoEncontradoException("No existe ese cliente.");
        }
        if (pago.fecha().isAfter(LocalDate.now(reloj))) {
            throw new PagoNoPermitidoException("La fecha no puede ser después de hoy.", "fecha");
        }
        boolean recibe = pagos.receptorActivo(pago.idReceptor())
                .orElseThrow(() -> new NoEncontradoException("No existe esa persona."));
        if (!recibe) {
            throw new PagoNoPermitidoException("Esa persona ya no recibe pagos.", "idReceptor");
        }
        if (pago.idCanal() != null && !pagos.canalActivo(pago.idCanal())
                .orElseThrow(() -> new NoEncontradoException("No existe ese canal."))) {
            throw new PagoNoPermitidoException("Ese canal está desactivado.", "idCanal");
        }
        pagos.guardar(pago);
        return cuentaDe(pago.idCliente());
    }

    // RF-08, D58(1): lo pagado pasa a la siguiente o queda a favor, y la fecha no se vuelve a cobrar (D61(1)). Se anula
    // también en un cliente o una moto de baja (D61(5)). Si es de otro cliente, no existe para este.
    public Cuenta anularMensualidad(Long idCliente, Long idCargo, String motivo) {
        if (!cargos.existeElCliente(idCliente)) {
            throw new NoEncontradoException("No existe ese cliente.");
        }
        Cargo cargo = cargos.cargosDelCliente(idCliente).stream().filter(c -> c.id().equals(idCargo)).findFirst()
                .orElseThrow(() -> new NoEncontradoException("No existe esa mensualidad."));
        if (cargo.anulado() || !cargos.anular(idCargo, motivo)) {
            throw new ConflictoException("Ya está anulado.");
        }
        return cuentaDe(idCliente);
    }

    // RF-08, CD-08: las mensualidades que cubría vuelven a deber.
    public Cuenta anularPago(Long idCliente, Long idPago, String motivo) {
        if (!cargos.existeElCliente(idCliente)) {
            throw new NoEncontradoException("No existe ese cliente.");
        }
        Pago pago = pagos.pagosDelCliente(idCliente).stream().filter(p -> p.id().equals(idPago)).findFirst()
                .orElseThrow(() -> new NoEncontradoException("No existe ese pago."));
        if (pago.anulado() || !pagos.anular(idPago, motivo)) {
            throw new ConflictoException("Ya está anulado.");
        }
        return cuentaDe(idCliente);
    }

    public Optional<LocalDate> fechaDeInicio() {
        return cargos.cuentaDesde();
    }

    // RN-10: mover la fecha no borra ni anula cargos ya generados.
    public LocalDate ponerFechaDeInicio(LocalDate fecha) {
        cargos.ponerCuentaDesde(fecha);
        return fecha;
    }

    public int umbralDeAtraso() {
        return cargos.umbralDeAtraso();
    }

    // RF-38, D63(7): solo cambia la etiqueta POR_COBRAR o ATRASADO; ningún cargo cambia ni se cobra recargo.
    public int ponerUmbralDeAtraso(int dias) {
        cargos.ponerUmbralDeAtraso(dias);
        return dias;
    }

    // RF-09, D62: como la cuenta, pero de todos los clientes a la vez y con las mismas consultas para 3 o para 30
    // (RNF-24). Sin @Transactional por la misma razón que cuentaDe.
    public CuadernoDigital cuaderno() {
        try {
            generarLosOmitidosDeTodos();
        } catch (CargoRepetidoException choque) {
            generarLosOmitidosDeTodos();
        }
        Optional<LocalDate> cuentaDesde = cargos.cuentaDesde();
        Map<Long, List<Pago>> pagosPorCliente = pagos.pagosPorCliente();
        List<ClienteDelCuaderno> clientes = cargos.clientesConSusCargos().stream()
                .map(c -> new ClienteDelCuaderno(c.idCliente(), c.alias(), c.baja(), c.motos(), c.cargos(),
                        pagosPorCliente.getOrDefault(c.idCliente(), List.of())))
                .toList();
        int umbral = cargos.umbralDeAtraso();
        return new CuadernoDigital(cuentaDesde, umbral,
                Cuaderno.de(clientes, mensualidad(), cuentaDesde, LocalDate.now(reloj), umbral));
    }

    // D62(6): sin mes, el de hoy en Bogotá (RN-14).
    public Recaudado recaudado(Optional<YearMonth> mes) {
        YearMonth elMes = mes.orElseGet(() -> YearMonth.now(reloj));
        return Recaudado.de(elMes, pagos.recibidosEn(elMes));
    }

    private void generarLosOmitidos(Long idCliente) {
        Optional<LocalDate> cuentaDesde = cargos.cuentaDesde();
        if (cuentaDesde.isEmpty()) {
            return;
        }
        guardarSiFaltan(faltantes(cuentaDesde, mensualidad(), cargos.motosDelCliente(idCliente),
                cargos.cargosDelCliente(idCliente)));
    }

    private void generarLosOmitidosDeTodos() {
        Optional<LocalDate> cuentaDesde = cargos.cuentaDesde();
        if (cuentaDesde.isEmpty()) {
            return;
        }
        SeriePrecios mensualidad = mensualidad();
        guardarSiFaltan(cargos.clientesConSusCargos().stream()
                .flatMap(c -> faltantes(cuentaDesde, mensualidad, c.motos(), c.cargos()).stream())
                .toList());
    }

    private List<CargoNuevo> faltantes(Optional<LocalDate> cuentaDesde, SeriePrecios mensualidad,
            List<MotoACobrar> motos, List<Cargo> existentes) {
        List<CargoNuevo> faltantes = new ArrayList<>();
        for (MotoACobrar moto : motos) {
            Set<LocalDate> fechas = existentes.stream()
                    .filter(c -> c.idMoto().equals(moto.idMoto()) && c.tipo() == TipoDeCargo.MENSUALIDAD)
                    .map(Cargo::fecha).collect(Collectors.toSet());
            faltantes.addAll(generador.faltantes(cuentaDesde, moto, mensualidad, fechas));
        }
        return faltantes;
    }

    private void guardarSiFaltan(List<CargoNuevo> faltantes) {
        if (!faltantes.isEmpty()) {
            cargos.guardar(faltantes);
        }
    }

    private SeriePrecios mensualidad() {
        return new SeriePrecios(precios.deConcepto(Concepto.MENSUALIDAD).filas(), reloj);
    }
}

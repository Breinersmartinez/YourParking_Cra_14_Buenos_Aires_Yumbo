package com.example.parking_management.cuenta.casosdeuso;

import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.CargoRepetidoException;
import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.EstadoDeCuenta;
import com.example.parking_management.cuenta.dominio.GeneradorDeCargos;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.Pago;
import com.example.parking_management.cuenta.dominio.PagoNoPermitidoException;
import com.example.parking_management.cuenta.dominio.PagoNuevo;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.RepositorioDePagos;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.cuenta.dominio.SeriePrecios;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.exception.NoEncontradoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// Cuenta de un cliente: antes de leerla genera los cargos que se omitieron hasta hoy, sin depender de que el servidor
// haya estado despierto (RF-05, RN-14, CD-22), y calcula qué cubren los pagos y el saldo (RN-06, RN-07). Registra
// pagos y lee y pone la fecha de inicio (D58(8)). No sabe de HTTP ni de permisos; anular llega en BSM-31.
@Service
public class LibroDeCuenta {

    // Los cargos y los pagos válidos; los anulados se muestran en BSM-31.
    public record Cuenta(Optional<LocalDate> cuentaDesde, List<MotoACobrar> motos,
                         List<EstadoDeCuenta.CargoCubierto> cargos, List<Pago> pagos, BigDecimal saldo) {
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
        EstadoDeCuenta estado = EstadoDeCuenta.de(cargos.cargosDelCliente(idCliente), delCliente, LocalDate.now(reloj));
        return new Cuenta(cargos.cuentaDesde(), cargos.motosDelCliente(idCliente), estado.cargos(),
                delCliente.stream().filter(p -> !p.anulado()).toList(), estado.saldo());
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

    public Optional<LocalDate> fechaDeInicio() {
        return cargos.cuentaDesde();
    }

    // RN-10: mover la fecha no borra ni anula cargos ya generados.
    public LocalDate ponerFechaDeInicio(LocalDate fecha) {
        cargos.ponerCuentaDesde(fecha);
        return fecha;
    }

    private void generarLosOmitidos(Long idCliente) {
        Optional<LocalDate> cuentaDesde = cargos.cuentaDesde();
        if (cuentaDesde.isEmpty()) {
            return;
        }
        SeriePrecios mensualidad = new SeriePrecios(precios.deConcepto(Concepto.MENSUALIDAD).filas(), reloj);
        List<Cargo> existentes = cargos.cargosDelCliente(idCliente);
        List<CargoNuevo> faltantes = new ArrayList<>();
        for (MotoACobrar moto : cargos.motosDelCliente(idCliente)) {
            Set<LocalDate> fechas = existentes.stream().filter(c -> c.idMoto().equals(moto.idMoto()) && c.tipo() == TipoDeCargo.MENSUALIDAD)
                    .map(Cargo::fecha).collect(Collectors.toSet());
            faltantes.addAll(generador.faltantes(cuentaDesde, moto, mensualidad, fechas));
        }
        if (!faltantes.isEmpty()) {
            cargos.guardar(faltantes);
        }
    }
}

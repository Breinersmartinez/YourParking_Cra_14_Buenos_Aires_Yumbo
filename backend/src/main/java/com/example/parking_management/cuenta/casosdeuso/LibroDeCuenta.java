package com.example.parking_management.cuenta.casosdeuso;

import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.CargoRepetidoException;
import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.GeneradorDeCargos;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.cuenta.dominio.Saldo;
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
// haya estado despierto (RF-05, RN-14, CD-22), y calcula el saldo (RN-06). También lee y pone la fecha de inicio
// (D58(8)). No sabe de HTTP ni de permisos; los pagos llegan en BSM-30.
@Service
public class LibroDeCuenta {

    public record Cuenta(Optional<LocalDate> cuentaDesde, List<MotoACobrar> motos, List<Cargo> cargos,
                         BigDecimal saldo) {
    }

    private final RepositorioDeCargos cargos;
    private final RepositorioDePrecios precios;
    private final GeneradorDeCargos generador;
    private final Clock reloj;

    public LibroDeCuenta(RepositorioDeCargos cargos, RepositorioDePrecios precios, Clock reloj) {
        this.cargos = cargos;
        this.precios = precios;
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
        List<Cargo> delCliente = cargos.cargosDelCliente(idCliente);
        return new Cuenta(cargos.cuentaDesde(), cargos.motosDelCliente(idCliente), delCliente, Saldo.de(delCliente, List.of()));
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

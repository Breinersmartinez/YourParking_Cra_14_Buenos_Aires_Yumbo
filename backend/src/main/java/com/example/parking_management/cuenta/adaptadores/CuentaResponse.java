package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.EstadoDelMes;
import com.example.parking_management.cuenta.dominio.MetodoDePago;
import com.example.parking_management.cuenta.dominio.MotoACobrar;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// La cuenta de un cliente: sus cargos, del más nuevo al más viejo, con su estado, lo que falta y los días de atraso
// (RN-11), sus pagos, el saldo (negativo es a favor, RN-07) y la fecha de inicio, que sin valor la pantalla avisa
// (RF-07, CD-29). Lo anulado no se lista hasta BSM-31, que lo muestra con su motivo.
public record CuentaResponse(LocalDate cuentaDesde, BigDecimal saldo, List<CargoResponse> cargos,
                             List<PagoResponse> pagos) {

    public record CargoResponse(Long id, LocalDate fecha, BigDecimal valor, Long idMoto, String placa,
                                String descripcion, EstadoDelMes estado, BigDecimal falta, long diasDeAtraso) {
    }

    // El canal es nulo en efectivo o si no se eligió; la persona va por su nombre de hoy (D59(3)).
    public record PagoResponse(Long id, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, String canal,
                               String recibio, String nota) {
    }

    static CuentaResponse de(LibroDeCuenta.Cuenta cuenta) {
        Map<Long, MotoACobrar> motos = cuenta.motos().stream()
                .collect(Collectors.toMap(MotoACobrar::idMoto, Function.identity()));
        List<CargoResponse> cargos = cuenta.cargos().stream()
                .map(c -> new CargoResponse(c.cargo().id(), c.cargo().fecha(), c.cargo().valor(), c.cargo().idMoto(),
                        motos.get(c.cargo().idMoto()).placa(), motos.get(c.cargo().idMoto()).descripcion(), c.estado(),
                        c.falta(), c.diasDeAtraso()))
                .toList();
        List<PagoResponse> pagos = cuenta.pagos().stream()
                .map(p -> new PagoResponse(p.id(), p.fecha(), p.monto(), p.metodo(), p.canal(), p.recibio(), p.nota()))
                .toList();
        return new CuentaResponse(cuenta.cuentaDesde().orElse(null), cuenta.saldo(), cargos, pagos);
    }
}

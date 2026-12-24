package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.EstadoDelMes;
import com.example.parking_management.cuenta.dominio.MetodoDePago;
import com.example.parking_management.cuenta.dominio.MotoACobrar;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// La cuenta de un cliente: sus cargos, del más nuevo al más viejo, con su estado, lo que falta y los días de atraso
// (RN-11), sus pagos con quién los registró (RF-25), el saldo (negativo es a favor, RN-07) y la fecha de inicio, que
// sin valor la pantalla avisa (RF-07, CD-29). Lo anulado va en sus propias listas, con quién, cuándo y por qué (RN-10).
public record CuentaResponse(LocalDate cuentaDesde, BigDecimal saldo, List<CargoResponse> cargos,
                             List<PagoResponse> pagos, List<CargoAnuladoResponse> cargosAnulados,
                             List<PagoAnuladoResponse> pagosAnulados) {

    public record CargoResponse(Long id, LocalDate fecha, BigDecimal valor, Long idMoto, String placa,
                                String descripcion, EstadoDelMes estado, BigDecimal falta, long diasDeAtraso) {
    }

    // El canal es nulo en efectivo o si no se eligió; la persona va por su nombre de hoy (D59(3)). Quien registró es
    // el usuario de la app, que no es quien recibió (D61(2)); la hora es la de Bogotá (D61(3)).
    public record PagoResponse(Long id, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, String canal,
                               String recibio, String nota, String registradoPor, LocalDateTime registradoEl) {
    }

    public record CargoAnuladoResponse(Long id, LocalDate fecha, BigDecimal valor, Long idMoto, String placa,
                                       String descripcion, String anuladoPor, LocalDateTime anuladoEl, String motivo) {
    }

    public record PagoAnuladoResponse(Long id, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, String canal,
                                      String recibio, String nota, String registradoPor, LocalDateTime registradoEl,
                                      String anuladoPor, LocalDateTime anuladoEl, String motivo) {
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
                .map(p -> new PagoResponse(p.id(), p.fecha(), p.monto(), p.metodo(), p.canal(), p.recibio(), p.nota(),
                        p.registradoPor(), p.registradoEl()))
                .toList();
        List<CargoAnuladoResponse> cargosAnulados = cuenta.cargosAnulados().stream()
                .map(c -> new CargoAnuladoResponse(c.id(), c.fecha(), c.valor(), c.idMoto(),
                        motos.get(c.idMoto()).placa(), motos.get(c.idMoto()).descripcion(), c.anulacion().por(),
                        c.anulacion().el(), c.anulacion().motivo()))
                .toList();
        List<PagoAnuladoResponse> pagosAnulados = cuenta.pagosAnulados().stream()
                .map(p -> new PagoAnuladoResponse(p.id(), p.fecha(), p.monto(), p.metodo(), p.canal(), p.recibio(),
                        p.nota(), p.registradoPor(), p.registradoEl(), p.anulacion().por(), p.anulacion().el(),
                        p.anulacion().motivo()))
                .toList();
        return new CuentaResponse(cuenta.cuentaDesde().orElse(null), cuenta.saldo(), cargos, pagos, cargosAnulados,
                pagosAnulados);
    }
}

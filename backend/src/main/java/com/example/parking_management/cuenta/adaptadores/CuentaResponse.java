package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.MotoACobrar;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// La cuenta de un cliente: sus cargos, del más nuevo al más viejo, el saldo y la fecha de inicio, que sin valor la
// pantalla avisa (RF-07, CD-29). Los cargos anulados no se listan hasta BSM-31, que los muestra con su motivo.
public record CuentaResponse(LocalDate cuentaDesde, BigDecimal saldo, List<CargoResponse> cargos) {

    public record CargoResponse(Long id, LocalDate fecha, BigDecimal valor, Long idMoto, String placa,
                                String descripcion) {
    }

    static CuentaResponse de(LibroDeCuenta.Cuenta cuenta) {
        Map<Long, MotoACobrar> motos = cuenta.motos().stream()
                .collect(Collectors.toMap(MotoACobrar::idMoto, Function.identity()));
        List<CargoResponse> cargos = cuenta.cargos().stream().filter(c -> !c.anulado())
                .map(c -> new CargoResponse(c.id(), c.fecha(), c.valor(), c.idMoto(), motos.get(c.idMoto()).placa(),
                        motos.get(c.idMoto()).descripcion()))
                .toList();
        return new CuentaResponse(cuenta.cuentaDesde().orElse(null), cuenta.saldo(), cargos);
    }
}

package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.Atraso;
import com.example.parking_management.cuenta.dominio.Cuaderno;
import com.example.parking_management.cuenta.dominio.EstadoDelMes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

// El cuaderno digital (RF-09, D62): una fila por cliente con una celda por mes, en el orden de meses. Un mes sin
// mensualidades va con estado nulo y, si su día de pago aún no llega, con vence (D63(8)). Sin fecha de inicio,
// cuentaDesde es nula (CD-29). Saldo negativo es a favor (RN-07); atraso nulo, sin deuda (RF-38). Solo traduce: no
// calcula estados, vencimientos ni orden; eso lo hace Cuaderno.
public record CuadernoResponse(LocalDate cuentaDesde, int umbral, List<YearMonth> meses, List<FilaResponse> filas) {

    public record FilaResponse(Long idCliente, String alias, LocalDate fechaBaja, List<Integer> diasDePago,
                               BigDecimal saldo, long diasDeAtraso, Atraso atraso, List<CeldaResponse> celdas) {
    }

    public record CeldaResponse(EstadoDelMes estado, BigDecimal falta, long diasDeAtraso, Atraso atraso,
                                LocalDate vence) {
    }

    static CuadernoResponse de(LibroDeCuenta.CuadernoDigital digital) {
        Cuaderno cuaderno = digital.cuaderno();
        List<FilaResponse> filas = cuaderno.filas().stream()
                .map(f -> new FilaResponse(f.idCliente(), f.alias(), f.baja(), f.diasDePago(), f.saldo(),
                        f.diasDeAtraso(), f.atraso(), cuaderno.meses().stream()
                        .map(mes -> f.celda(mes)
                                .map(c -> new CeldaResponse(c.estado(), c.falta(), c.diasDeAtraso(), c.atraso(), null))
                                .orElseGet(() -> new CeldaResponse(null, BigDecimal.ZERO, 0, null,
                                        f.vence(mes).orElse(null))))
                        .toList()))
                .toList();
        return new CuadernoResponse(digital.cuentaDesde().orElse(null), digital.umbral(), cuaderno.meses(), filas);
    }
}

package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.Atraso;
import com.example.parking_management.cuenta.dominio.Cuaderno;
import com.example.parking_management.cuenta.dominio.EstadoDelMes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

// El cuaderno digital (RF-09, D62): los meses que se muestran y una fila por cliente con una celda por cada uno, en el
// mismo orden. Un mes sin mensualidades va con estado nulo. Sin fecha de inicio, cuentaDesde es nula y la pantalla
// avisa (CD-29). Saldo negativo es a favor (RN-07); atraso nulo, sin deuda (RF-38). Solo traduce: no calcula estados
// ni ordena filas, eso lo hace Cuaderno.
public record CuadernoResponse(LocalDate cuentaDesde, int umbral, List<YearMonth> meses, List<FilaResponse> filas) {

    public record FilaResponse(Long idCliente, String alias, List<Integer> diasDePago, BigDecimal saldo,
                               long diasDeAtraso, Atraso atraso, List<CeldaResponse> celdas) {
    }

    public record CeldaResponse(EstadoDelMes estado, BigDecimal falta, long diasDeAtraso, Atraso atraso) {
    }

    private static final CeldaResponse VACIA = new CeldaResponse(null, BigDecimal.ZERO, 0, null);

    static CuadernoResponse de(LibroDeCuenta.CuadernoDigital digital) {
        Cuaderno cuaderno = digital.cuaderno();
        List<FilaResponse> filas = cuaderno.filas().stream()
                .map(f -> new FilaResponse(f.idCliente(), f.alias(), f.diasDePago(), f.saldo(), f.diasDeAtraso(),
                        f.atraso(), cuaderno.meses().stream()
                        .map(mes -> f.celda(mes)
                                .map(c -> new CeldaResponse(c.estado(), c.falta(), c.diasDeAtraso(), c.atraso()))
                                .orElse(VACIA))
                        .toList()))
                .toList();
        return new CuadernoResponse(digital.cuentaDesde().orElse(null), digital.umbral(), cuaderno.meses(), filas);
    }
}

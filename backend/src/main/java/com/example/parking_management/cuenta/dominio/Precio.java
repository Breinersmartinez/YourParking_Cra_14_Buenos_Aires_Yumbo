package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Una fila de la historia de precios de un concepto o de una moto (RF-16, RF-17). En el precio propio, sin valor
// significa «vuelve a la tarifa estándar». No guarda quién la anuló ni cuándo: eso lo anota el adaptador (RN-10).
public record Precio(Long id, BigDecimal valor, LocalDate desde, boolean anulado) {
}

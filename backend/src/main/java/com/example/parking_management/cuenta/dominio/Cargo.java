package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un cargo ya guardado de una moto: la fecha de su ciclo y el valor que tenía la mensualidad ese día (RN-09).
// Anulado se queda en la lista pero no suma (RN-10); quién lo anuló y por qué lo anota el adaptador.
public record Cargo(Long id, Long idMoto, TipoDeCargo tipo, LocalDate fecha, BigDecimal valor, boolean anulado) {
}

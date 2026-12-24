package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un cargo ya guardado de una moto: la fecha de su ciclo y el valor que tenía la mensualidad ese día (RN-09).
// Anulado se queda en la lista pero no suma y su fecha no se vuelve a cobrar (RN-10, D58(1), D61(1)).
public record Cargo(Long id, Long idMoto, TipoDeCargo tipo, LocalDate fecha, BigDecimal valor, Anulacion anulacion) {

    public boolean anulado() {
        return anulacion != null;
    }
}

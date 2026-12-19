package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Precio;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PrecioResponse(Long id, BigDecimal valor, LocalDate desde) {

    static PrecioResponse de(Precio precio) {
        return new PrecioResponse(precio.id(), precio.valor(), precio.desde());
    }
}

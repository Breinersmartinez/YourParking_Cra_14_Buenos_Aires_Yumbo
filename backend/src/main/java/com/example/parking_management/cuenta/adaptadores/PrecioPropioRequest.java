package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.dto.NoAntesDelCuaderno;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Precio propio de una moto desde una fecha. Sin valor, la moto vuelve a la tarifa estándar desde esa fecha (RF-17).
// Mismas reglas de valor y de fecha que PrecioRequest (D57(3), D57(5)).
@Getter
@Setter
@NoArgsConstructor
public class PrecioPropioRequest {
    @DecimalMin(value = "1", message = "el precio va de $1 a $1.000.000")
    @DecimalMax(value = "1000000", message = "el precio va de $1 a $1.000.000")
    @Digits(integer = 7, fraction = 0, message = "el precio va en pesos enteros")
    private BigDecimal valor;

    @NotNull(message = "escriba desde cuándo rige")
    @NoAntesDelCuaderno
    private LocalDate desde;
}

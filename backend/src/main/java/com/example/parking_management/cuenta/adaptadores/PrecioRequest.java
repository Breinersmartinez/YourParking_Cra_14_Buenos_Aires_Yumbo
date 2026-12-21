package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Concepto;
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

// Precio nuevo de un concepto: pesos enteros de $1 a $1.000.000 (D57(5), RN-16) y una fecha que no sea anterior al
// cuaderno (D55, D57(3)). Que sea de hoy o después lo decide el dominio, porque el primer precio puede ser pasado.
@Getter
@Setter
@NoArgsConstructor
public class PrecioRequest {
    @NotNull(message = "elija el concepto")
    private Concepto concepto;

    @NotNull(message = "escriba el precio")
    @DecimalMin(value = "1", message = "el precio va de $1 a $1.000.000")
    @DecimalMax(value = "1000000", message = "el precio va de $1 a $1.000.000")
    @Digits(integer = 7, fraction = 0, message = "el precio va en pesos enteros")
    private BigDecimal valor;

    @NotNull(message = "escriba desde cuándo rige")
    @NoAntesDelCuaderno
    private LocalDate desde;
}

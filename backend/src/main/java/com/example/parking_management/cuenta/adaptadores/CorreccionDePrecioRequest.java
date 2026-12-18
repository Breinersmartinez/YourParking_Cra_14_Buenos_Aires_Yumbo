package com.example.parking_management.cuenta.adaptadores;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Corregir un precio cambia solo su valor: la fila nueva conserva la fecha de la corregida (D54(1), D57(2)).
@Getter
@Setter
@NoArgsConstructor
public class CorreccionDePrecioRequest {
    @NotNull(message = "escriba el precio")
    @DecimalMin(value = "1", message = "el precio va de $1 a $1.000.000")
    @DecimalMax(value = "1000000", message = "el precio va de $1 a $1.000.000")
    @Digits(integer = 7, fraction = 0, message = "el precio va en pesos enteros")
    private BigDecimal valor;
}

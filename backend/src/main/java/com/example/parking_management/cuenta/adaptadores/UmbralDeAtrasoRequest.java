package com.example.parking_management.cuenta.adaptadores;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// El umbral N de RF-38, que el ADMIN cambia en la tarjeta «Atraso» (D63(7)): de 1 a 30 días, como el CHECK de V9
// (D62(5)). Un solo mensaje, el aprobado para la pantalla, para el vacío y para los dos límites. No cambia cargos.
@Getter
@Setter
@NoArgsConstructor
public class UmbralDeAtrasoRequest {
    @NotNull(message = "Escriba un número de días de 1 a 30.")
    @Min(value = 1, message = "Escriba un número de días de 1 a 30.")
    @Max(value = 30, message = "Escriba un número de días de 1 a 30.")
    private Integer umbral;
}

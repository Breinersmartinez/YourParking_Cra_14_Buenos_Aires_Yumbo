package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.dto.NoAntesDelCuaderno;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// «Usar la app desde el» (D58(8), D58(16)): la fecha desde la que la app anota mensualidades. La más antigua es la
// del cuaderno (D55); el mensaje de esa regla es el aprobado por el dueño para la pantalla.
@Getter
@Setter
@NoArgsConstructor
public class CuentaDesdeRequest {
    @NotNull(message = "escriba la fecha")
    @NoAntesDelCuaderno(message = "La fecha no puede ser antes del 1 ene 2025.")
    private LocalDate cuentaDesde;
}

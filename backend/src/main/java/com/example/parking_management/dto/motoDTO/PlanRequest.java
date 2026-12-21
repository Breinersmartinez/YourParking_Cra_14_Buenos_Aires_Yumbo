package com.example.parking_management.dto.motoDTO;

import com.example.parking_management.dto.NoAntesDelCuaderno;
import com.example.parking_management.model.moto.TipoPlan;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Plan inicial o corrección de un plan: puede empezar antes de hoy, porque el cuaderno trae clientes antiguos
// (D53(6), D53(12), D54(1)), pero no antes del cuaderno (D55).
@Getter
@Setter
@NoArgsConstructor
public class PlanRequest {
    @NotNull(message = "elija mensual o por días")
    private TipoPlan tipo;

    @NotNull(message = "escriba la fecha de inicio")
    @NoAntesDelCuaderno
    private LocalDate desde;
}

package com.example.parking_management.dto.motoDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Una moto entra siempre con su plan inicial (RN-01, D53(5)).
@Getter
@Setter
@NoArgsConstructor
public class MotoNuevaRequest extends MotoRequest {
    @NotNull(message = "elija el plan de la moto")
    @Valid
    private PlanRequest plan;
}

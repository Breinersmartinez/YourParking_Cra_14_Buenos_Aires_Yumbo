package com.example.parking_management.dto.motoDTO;

import com.example.parking_management.model.moto.TipoPlan;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// D53(12): un cambio de plan rige desde hoy o después; lo pasado ya se cobró con el plan anterior.
@Getter
@Setter
@NoArgsConstructor
public class CambioDePlanRequest {
    @NotNull(message = "elija mensual o por días")
    private TipoPlan tipo;

    @NotNull(message = "escriba desde cuándo rige")
    @FutureOrPresent(message = "el cambio rige desde hoy o después")
    private LocalDate desde;
}

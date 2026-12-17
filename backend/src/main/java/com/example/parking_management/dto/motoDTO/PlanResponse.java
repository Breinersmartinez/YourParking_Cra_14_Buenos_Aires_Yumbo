package com.example.parking_management.dto.motoDTO;

import com.example.parking_management.model.moto.TipoPlan;

import java.time.LocalDate;

public record PlanResponse(Long id, TipoPlan tipo, LocalDate desde) {
}

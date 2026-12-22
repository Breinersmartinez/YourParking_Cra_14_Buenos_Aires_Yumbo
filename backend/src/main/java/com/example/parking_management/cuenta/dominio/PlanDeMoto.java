package com.example.parking_management.cuenta.dominio;

import java.time.LocalDate;

// Un plan sin anular de la moto desde una fecha (D53(5)). En el mensual, el día de DESDE es el día de pago (RN-02).
// Rige hasta antes del DESDE del siguiente plan; uno por días no genera cargos hasta I7.
public record PlanDeMoto(LocalDate desde, boolean mensual) {
}

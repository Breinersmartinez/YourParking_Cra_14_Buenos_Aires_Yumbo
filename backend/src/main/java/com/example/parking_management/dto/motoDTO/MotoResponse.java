package com.example.parking_management.dto.motoDTO;

import java.time.LocalDate;
import java.util.List;

// El plan que rige hoy, el que regía antes y los cambios que todavía no rigen, que son los únicos que se pueden anular
// (D53(5), D53(14)).
public record MotoResponse(Long id, String placa, String descripcion, LocalDate fechaBaja, PlanResponse planVigente,
                           PlanResponse planAnterior, List<PlanResponse> cambiosProgramados) {
}

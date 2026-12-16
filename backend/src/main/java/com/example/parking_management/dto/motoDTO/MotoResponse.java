package com.example.parking_management.dto.motoDTO;

import java.time.LocalDate;
import java.util.List;

// El plan que rige hoy, los que rigieron antes, del más antiguo al más reciente, y los cambios que todavía no rigen,
// que son los únicos que se pueden anular; cualquiera de todos se puede corregir (D53(5), D53(14), D54(1)).
public record MotoResponse(Long id, String placa, String descripcion, LocalDate fechaBaja, PlanResponse planVigente,
                           List<PlanResponse> planesAnteriores, List<PlanResponse> cambiosProgramados) {
}

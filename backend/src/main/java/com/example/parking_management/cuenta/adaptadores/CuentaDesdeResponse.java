package com.example.parking_management.cuenta.adaptadores;

import java.time.LocalDate;

// «Usar la app desde el» (D58(8), D58(16)), o nula mientras el ADMIN no la ponga; sin ella no se genera ningún
// cargo. No viaja en la respuesta pública del negocio (CS-11).
public record CuentaDesdeResponse(LocalDate cuentaDesde) {
}

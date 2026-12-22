package com.example.parking_management.cuenta.adaptadores;

import java.time.LocalDate;

// La fecha de inicio, o nula mientras el ADMIN no la ponga. No viaja en la respuesta pública del negocio (CS-11).
public record CuentaDesdeResponse(LocalDate cuentaDesde) {
}

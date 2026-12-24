package com.example.parking_management.cuenta.adaptadores;

// El umbral N de RF-38 (D62(5)): hasta N días después del día de pago, POR_COBRAR; desde N + 1, ATRASADO. Solo lo
// leen Configuración y el cuaderno; no viaja en la respuesta pública del negocio (CS-11).
public record UmbralDeAtrasoResponse(int umbral) {
}

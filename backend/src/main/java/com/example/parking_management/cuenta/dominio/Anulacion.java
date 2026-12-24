package com.example.parking_management.cuenta.dominio;

import java.time.LocalDateTime;

// Quién anuló una mensualidad o un pago, cuándo (hora de Bogotá) y por qué (RN-10, RF-25). Quien la tiene se queda en
// la cuenta pero no suma ni cubre nada. «Por» es el nombre del usuario, o su correo si ya no está (D61(2)).
public record Anulacion(String por, LocalDateTime el, String motivo) {
}

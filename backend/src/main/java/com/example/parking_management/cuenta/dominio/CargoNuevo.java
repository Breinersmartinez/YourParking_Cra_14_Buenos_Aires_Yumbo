package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un cargo mensual que falta generar: el ciclo de esa moto y la mensualidad que regía ese día (RN-09).
// Lo produce GeneradorDeCargos y lo guarda el repositorio; no lleva id ni anulación porque aún no existe.
public record CargoNuevo(Long idMoto, LocalDate fecha, BigDecimal valor) {
}

package com.example.parking_management.cuenta.dominio;

// RN-11: estado de una mensualidad, calculado y nunca escrito a mano. ADELANTADO, que es de los meses sin cargo
// todavía, se calcula con la cuadrícula del cuaderno (BSM-32, D60(6)).
public enum EstadoDelMes {
    PAGADO,
    PARCIAL,
    DEBE
}

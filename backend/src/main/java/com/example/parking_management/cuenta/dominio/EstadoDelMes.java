package com.example.parking_management.cuenta.dominio;

// RN-11: estado de una mensualidad o de un mes del cuaderno, calculado y nunca escrito a mano. ADELANTADO es de un mes
// que aún no tiene mensualidad y que lo pagado de más ya cubre entero; solo lo da el cuaderno (D60(6), D62(2)).
public enum EstadoDelMes {
    PAGADO,
    PARCIAL,
    DEBE,
    ADELANTADO
}

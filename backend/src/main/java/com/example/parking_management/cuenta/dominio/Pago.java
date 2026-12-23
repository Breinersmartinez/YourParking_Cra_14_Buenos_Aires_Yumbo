package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un pago ya guardado de un cliente, con quién recibió el dinero y el canal por su nombre de hoy (D59(3)); el canal
// es nulo en efectivo o si no se eligió. Anulado se queda en la lista pero no cubre nada (RN-10).
public record Pago(Long id, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, String canal, String recibio,
                   String nota, boolean anulado) {
}

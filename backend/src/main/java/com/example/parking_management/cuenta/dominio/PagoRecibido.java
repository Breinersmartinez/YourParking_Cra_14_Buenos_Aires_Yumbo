package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un pago visto desde quien recibió el dinero (RF-27, D14): la persona por su nombre de hoy (D59(3)), la fecha y el
// monto. Lo usa lo recaudado; el anulado viene marcado para que el cálculo lo deje fuera (RN-10). No trae el método
// ni el canal: lo recaudado por esos datos es de I5.
public record PagoRecibido(Long idReceptor, String nombre, LocalDate fecha, BigDecimal monto, boolean anulado) {
}

package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Un pago ya guardado de un cliente, con quién recibió el dinero y el canal por su nombre de hoy (D59(3)); el canal
// es nulo en efectivo o si no se eligió. Quién lo registró y cuándo no es quien lo recibió (RF-25, RF-27). Anulado se
// queda en la lista pero no cubre nada (RN-10).
public record Pago(Long id, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, String canal, String recibio,
                   String nota, String registradoPor, LocalDateTime registradoEl, Anulacion anulacion) {

    public boolean anulado() {
        return anulacion != null;
    }
}

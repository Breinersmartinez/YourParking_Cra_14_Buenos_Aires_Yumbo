package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo que llega para registrar un pago (RF-06, RF-27, RF-28): la persona y el canal por su fila, que el caso de uso
// comprueba activos antes de guardar (D58(10)). Quién lo registra lo pone la auditoría, no este registro.
public record PagoNuevo(Long idCliente, LocalDate fecha, BigDecimal monto, MetodoDePago metodo, Long idCanal,
                        Long idReceptor, String nota) {
}

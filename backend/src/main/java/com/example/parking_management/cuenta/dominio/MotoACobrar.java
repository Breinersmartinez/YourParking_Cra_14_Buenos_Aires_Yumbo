package com.example.parking_management.cuenta.dominio;

import java.time.LocalDate;
import java.util.List;

// Lo que la cuenta necesita saber de una moto: cómo se la reconoce en pantalla (la placa es opcional, D53(9)), sus
// planes sin anular y la fecha de baja, la suya o la de su cliente, la que llegue primero (RF-04). Sin baja, es nula.
public record MotoACobrar(Long idMoto, String placa, String descripcion, List<PlanDeMoto> planes, LocalDate baja) {
}

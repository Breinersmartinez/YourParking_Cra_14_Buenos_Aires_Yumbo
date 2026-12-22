package com.example.parking_management.cuenta.dominio;

import java.time.LocalDate;
import java.util.List;

// Lo que el generador necesita saber de una moto: sus planes sin anular y la fecha de baja, la suya o la de su
// cliente, la que llegue primero (RF-04). Sin baja, es nula.
public record MotoACobrar(Long idMoto, List<PlanDeMoto> planes, LocalDate baja) {
}

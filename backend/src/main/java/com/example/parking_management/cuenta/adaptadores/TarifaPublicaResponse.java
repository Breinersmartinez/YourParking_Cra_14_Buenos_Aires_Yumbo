package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Concepto;

import java.math.BigDecimal;

// Lo único que la página pública sabe de un precio: el concepto y su valor de hoy (RF-35, CS-09).
public record TarifaPublicaResponse(Concepto concepto, BigDecimal valor) {
}

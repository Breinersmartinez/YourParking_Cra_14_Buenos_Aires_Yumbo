package com.example.parking_management.cuenta.dominio;

// RF-16: los cinco conceptos que tienen precio. El conjunto es fijo: el ADMIN cambia sus precios, no los conceptos.
// No sabe de planes ni de cargos; el CHECK de PRECIO (V4) repite esta lista.
public enum Concepto {
    MENSUALIDAD,
    DIA_CLIENTE,
    VISITA_NOCHE,
    VISITA_DIA,
    VISITA_24H
}

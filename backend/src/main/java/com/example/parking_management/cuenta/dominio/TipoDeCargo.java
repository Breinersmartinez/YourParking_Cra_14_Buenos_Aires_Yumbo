package com.example.parking_management.cuenta.dominio;

// RF-05: lo que se cobra en un cargo. I4 solo genera la mensualidad; el cargo del día de un cliente por días
// llega en I7 (D58(13)) y la base ya lo admite como DIA.
public enum TipoDeCargo {
    MENSUALIDAD
}

package com.example.parking_management.cuenta.dominio;

// RN-12: con qué pagó el cliente. Es fijo; Nequi, Bancolombia y los demás son canales de la transferencia, que son
// una lista configurable (D19, D59). Solo se registra: no hay pasarela.
public enum MetodoDePago {
    EFECTIVO,
    TRANSFERENCIA
}

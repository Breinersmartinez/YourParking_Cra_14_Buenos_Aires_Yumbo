package com.example.parking_management.cuenta.dominio;

// RF-38, D58(6): etiqueta de una deuda según sus días de atraso y el umbral N. Solo se muestra: no cambia el cargo, no
// agrega recargo ni mueve el día de pago (RN-17). N días o menos es POR_COBRAR y más, ATRASADO (CD-24).
public enum Atraso {
    POR_COBRAR,
    ATRASADO;

    public static Atraso de(long dias, int umbral) {
        return dias <= umbral ? POR_COBRAR : ATRASADO;
    }
}

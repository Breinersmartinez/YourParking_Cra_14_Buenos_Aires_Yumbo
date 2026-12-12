package com.example.parking_management.exception;

import java.time.Duration;

// RNF-13: la IP agotó sus intentos de inicio de sesión; la API responde 429 con Retry-After.
public class DemasiadosIntentosException extends RuntimeException {

    private final long segundos;

    public DemasiadosIntentosException(Duration espera) {
        super("Demasiados intentos. Espere " + segundosDe(espera) + " segundos.");
        this.segundos = segundosDe(espera);
    }

    public long getSegundos() {
        return segundos;
    }

    // Se redondea hacia arriba, para que quien espere lo indicado ya encuentre la ventana cerrada.
    private static long segundosDe(Duration espera) {
        return Math.max(1, (espera.toMillis() + 999) / 1000);
    }
}

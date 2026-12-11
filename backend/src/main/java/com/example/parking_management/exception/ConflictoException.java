package com.example.parking_management.exception;

// El dato choca con uno que ya existe (correo o identificación repetidos): la API responde 409.
public class ConflictoException extends RuntimeException {

    public ConflictoException(String message) {
        super(message);
    }
}

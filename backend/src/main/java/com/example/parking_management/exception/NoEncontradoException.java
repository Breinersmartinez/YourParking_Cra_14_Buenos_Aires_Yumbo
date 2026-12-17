package com.example.parking_management.exception;

// El cliente, la moto o el plan del id no existe: la API responde 404 con su mensaje.
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String message) {
        super(message);
    }
}

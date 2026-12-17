package com.example.parking_management.exception;

// El dato choca con uno que ya existe (correo, identificación o placa repetidos) o con el estado del registro: la API
// responde 409. El campo, si lo hay, dice junto a qué casilla mostrar el mensaje (spec 03-clientes-motos, 4.4).
public class ConflictoException extends RuntimeException {

    private final String campo;

    public ConflictoException(String message) {
        this(message, null);
    }

    public ConflictoException(String message, String campo) {
        super(message);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}

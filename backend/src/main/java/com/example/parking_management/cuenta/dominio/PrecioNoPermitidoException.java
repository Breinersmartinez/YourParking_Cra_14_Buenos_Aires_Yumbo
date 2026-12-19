package com.example.parking_management.cuenta.dominio;

// Un precio que rompe una regla de 4.2 de la spec 03-precios-tarifas. El campo, si lo hay, dice junto a qué casilla
// se muestra el mensaje; el adaptador lo convierte en un 409.
public class PrecioNoPermitidoException extends RuntimeException {

    private final String campo;

    public PrecioNoPermitidoException(String mensaje, String campo) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}

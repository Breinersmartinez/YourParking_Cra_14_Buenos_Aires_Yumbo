package com.example.parking_management.cuenta.dominio;

// Un pago que rompe una regla de 4.2 de la spec 04-pagos: fecha futura, persona o canal desactivado (D58(10), D59).
// El campo dice junto a qué casilla se muestra el mensaje; el adaptador lo convierte en un 409.
public class PagoNoPermitidoException extends RuntimeException {

    private final String campo;

    public PagoNoPermitidoException(String mensaje, String campo) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}

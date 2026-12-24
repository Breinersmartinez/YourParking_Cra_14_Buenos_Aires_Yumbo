package com.example.parking_management.cuenta.dominio;

// RNF-25: la base rechazó un cargo que otra petición ya había guardado (misma moto, tipo y fecha). Quien lo recibe
// vuelve a leer y no repite el cargo (CD-22).
public class CargoRepetidoException extends RuntimeException {

    public CargoRepetidoException(String message, Throwable causa) {
        super(message, causa);
    }
}

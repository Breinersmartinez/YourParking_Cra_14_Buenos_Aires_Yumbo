package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Precio;
import com.example.parking_management.cuenta.dominio.SeriePrecios;

import java.util.Comparator;
import java.util.List;

// La historia del precio propio de una moto: el que rige hoy, los programados y los anteriores, del más reciente al más
// antiguo (RF-17). Un `vigente` sin valor es «vuelve a la tarifa estándar»; vacío, la moto nunca tuvo precio propio.
public record PreciosPropiosResponse(PrecioResponse vigente, List<PrecioResponse> programados,
                                     List<PrecioResponse> anteriores) {

    static PreciosPropiosResponse de(SeriePrecios serie) {
        return new PreciosPropiosResponse(serie.vigente().map(PrecioResponse::de).orElse(null),
                serie.programados().stream().map(PrecioResponse::de).toList(),
                serie.anteriores().stream().sorted(Comparator.comparing(Precio::desde).reversed())
                        .map(PrecioResponse::de).toList());
    }
}

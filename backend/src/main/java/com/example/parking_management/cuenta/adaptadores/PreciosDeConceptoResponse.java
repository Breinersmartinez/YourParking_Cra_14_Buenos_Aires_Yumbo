package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.CambiosDePrecios;
import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.Precio;
import com.example.parking_management.cuenta.dominio.SeriePrecios;

import java.util.Comparator;
import java.util.List;

// La historia de un concepto para la pantalla de Tarifas: el que rige hoy, los programados y los anteriores, del más
// reciente al más antiguo (RF-16). Un concepto sin precio viene con `vigente` vacío.
public record PreciosDeConceptoResponse(Concepto concepto, PrecioResponse vigente, List<PrecioResponse> programados,
                                        List<PrecioResponse> anteriores) {

    static PreciosDeConceptoResponse de(CambiosDePrecios.SerieDeConcepto fila) {
        SeriePrecios serie = fila.serie();
        return new PreciosDeConceptoResponse(fila.concepto(), serie.vigente().map(PrecioResponse::de).orElse(null),
                serie.programados().stream().map(PrecioResponse::de).toList(),
                serie.anteriores().stream().sorted(Comparator.comparing(Precio::desde).reversed())
                        .map(PrecioResponse::de).toList());
    }
}

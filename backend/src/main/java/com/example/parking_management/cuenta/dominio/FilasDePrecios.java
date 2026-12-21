package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Las filas de una serie de precios (las de un concepto o las del precio propio de una moto) tal como las guarda la
// base. Anular sin borrar, con fecha y usuario, lo anota quien la implementa (RN-10).
public interface FilasDePrecios {

    List<Precio> filas();

    void agregar(BigDecimal valor, LocalDate desde);

    void anular(Long id);
}

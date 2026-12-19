package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

// RF-17, D57(4): un día de una moto por días cuesta su precio propio de ese día o, sin él o con «vuelve a la
// estándar», el de DIA_CLIENTE de ese mismo día. Solo calcula el valor; generar el cargo es de I4.
public final class PrecioDeUnDia {

    private PrecioDeUnDia() {
    }

    public static Optional<BigDecimal> de(SeriePrecios propio, SeriePrecios diaDeCliente, LocalDate dia) {
        return propio.vigenteEn(dia).map(Precio::valor)
                .or(() -> diaDeCliente.vigenteEn(dia).map(Precio::valor));
    }
}

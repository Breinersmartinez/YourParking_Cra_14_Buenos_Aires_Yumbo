package com.example.parking_management.cuenta.dominio;

import com.example.parking_management.cuenta.RelojAdelantable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// CD-15, CD-16 y CD-20 en su parte de precio: cuánto vale un día de una moto por días, sin Spring ni base. Los cargos
// que suman estos días son de I4.
class PrecioDeUnDiaTest {

    private final RelojAdelantable reloj = new RelojAdelantable("2026-12-17T10:00:00");

    private SeriePrecios serie(Precio... filas) {
        return new SeriePrecios(List.of(filas), reloj);
    }

    private static Precio precio(long id, Integer valor, String desde) {
        return new Precio(id, valor == null ? null : BigDecimal.valueOf(valor), LocalDate.parse(desde), false);
    }

    private static BigDecimal total(SeriePrecios propio, SeriePrecios estandar, String... dias) {
        BigDecimal suma = BigDecimal.ZERO;
        for (String dia : dias) {
            suma = suma.add(PrecioDeUnDia.de(propio, estandar, LocalDate.parse(dia)).orElseThrow());
        }
        return suma;
    }

    // CD-15: cliente nuevo por días, tarifa estándar de $6.000, 3 días.
    @Test
    void sinPrecioPropioCadaDiaCuestaLaTarifaEstandar() {
        SeriePrecios estandar = serie(precio(1, 6000, "2025-03-05"));

        assertThat(total(serie(), estandar, "2026-11-02", "2026-11-03", "2026-11-04")).isEqualByComparingTo("18000");
    }

    // CD-16: precio propio de $3.000 con tarifa estándar de $6.000, 2 días.
    @Test
    void elPrecioPropioReemplazaALaEstandar() {
        SeriePrecios estandar = serie(precio(1, 6000, "2025-03-05"));
        SeriePrecios propio = serie(precio(1, 3000, "2026-11-01"));

        assertThat(total(propio, estandar, "2026-11-02", "2026-11-03")).isEqualByComparingTo("6000");
    }

    // CD-20: el propio pasa de $3.000 a $6.000 desde el 1-dic; los días de noviembre no cambian.
    @Test
    void cambiarElPrecioPropioNoCambiaLosDiasAnteriores() {
        SeriePrecios estandar = serie(precio(1, 6000, "2025-03-05"));
        SeriePrecios propio = serie(precio(1, 3000, "2026-10-01"), precio(2, 6000, "2026-12-01"));

        assertThat(total(propio, estandar, "2026-11-10", "2026-11-11")).isEqualByComparingTo("6000");
        assertThat(total(propio, estandar, "2026-12-02", "2026-12-03")).isEqualByComparingTo("12000");
    }

    // RF-17: volver a la tarifa estándar es una fila sin valor desde una fecha; antes de ella sigue el propio.
    @Test
    void volverALaEstandarRigeDesdeSuFecha() {
        SeriePrecios estandar = serie(precio(1, 6000, "2025-03-05"));
        SeriePrecios propio = serie(precio(1, 3000, "2026-10-01"), precio(2, null, "2026-12-01"));

        assertThat(PrecioDeUnDia.de(propio, estandar, LocalDate.parse("2026-11-30")).get()).isEqualByComparingTo("3000");
        assertThat(PrecioDeUnDia.de(propio, estandar, LocalDate.parse("2026-12-01")).get()).isEqualByComparingTo("6000");
    }

    // D53(4): sin precio de DIA_CLIENTE ese día y sin propio, no hay valor.
    @Test
    void antesDelPrimerPrecioNoHayValor() {
        SeriePrecios estandar = serie(precio(1, 6000, "2026-12-01"));

        assertThat(PrecioDeUnDia.de(serie(), estandar, LocalDate.parse("2026-11-30"))).isEqualTo(Optional.empty());
    }
}

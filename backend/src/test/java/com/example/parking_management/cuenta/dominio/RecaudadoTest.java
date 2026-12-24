package com.example.parking_management.cuenta.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

// CD-23 (RF-27): lo recaudado en el mes por quien recibió el dinero, sin anulados ni pagos de otros meses.
class RecaudadoTest {

    private static final YearMonth NOVIEMBRE = YearMonth.parse("2026-11");

    private static PagoRecibido pago(long idReceptor, String nombre, String fecha, int monto, boolean anulado) {
        return new PagoRecibido(idReceptor, nombre, LocalDate.parse(fecha), BigDecimal.valueOf(monto), anulado);
    }

    @Test
    void cd23TotalPorPersonaYDelMes() {
        List<PagoRecibido> pagos = List.of(
                pago(2, "Marta", "2026-11-09", 25000, false),
                pago(2, "Marta", "2026-11-20", 25000, false),
                pago(1, "Julián", "2026-11-15", 50000, false),
                pago(2, "Marta", "2026-11-21", 25000, true),
                pago(1, "Julián", "2026-10-31", 30000, false));

        Recaudado recaudado = Recaudado.de(NOVIEMBRE, pagos);

        assertThat(recaudado.total()).isEqualByComparingTo("100000");
        assertThat(recaudado.porPersona())
                .extracting(Recaudado.PorPersona::idReceptor, Recaudado.PorPersona::nombre, p -> p.total().intValue())
                .containsExactly(tuple(1L, "Julián", 50000), tuple(2L, "Marta", 50000));
    }

    @Test
    void lasPersonasVanEnOrdenAlfabetico() {
        List<PagoRecibido> pagos = List.of(
                pago(1, "Marta", "2026-11-09", 25000, false),
                pago(2, "Álvaro", "2026-11-10", 25000, false));

        assertThat(Recaudado.de(NOVIEMBRE, pagos).porPersona()).extracting(Recaudado.PorPersona::nombre)
                .containsExactly("Álvaro", "Marta");
    }

    @Test
    void unMesSinPagosDaCero() {
        Recaudado recaudado = Recaudado.de(NOVIEMBRE, List.of(pago(1, "Julián", "2026-10-31", 30000, false)));

        assertThat(recaudado.total()).isEqualByComparingTo("0");
        assertThat(recaudado.porPersona()).isEmpty();
    }
}

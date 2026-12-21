package com.example.parking_management.cuenta.dominio;

import com.example.parking_management.cuenta.RelojAdelantable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Reglas de 4.2 de la spec 03-precios-tarifas sobre la historia de un concepto, sin Spring ni base. «Hoy» es el
// 2026-12-17 de Bogotá, fijo.
class SeriePreciosTest {

    private final RelojAdelantable reloj = new RelojAdelantable("2026-12-17T10:00:00");

    private static Precio precio(long id, int valor, String desde) {
        return new Precio(id, BigDecimal.valueOf(valor), LocalDate.parse(desde), false);
    }

    private static Precio anulado(long id, int valor, String desde) {
        return new Precio(id, BigDecimal.valueOf(valor), LocalDate.parse(desde), true);
    }

    private SeriePrecios serie(Precio... filas) {
        return new SeriePrecios(List.of(filas), reloj);
    }

    private static String campoDelRechazo(Runnable regla) {
        assertThatThrownBy(regla::run).isInstanceOf(PrecioNoPermitidoException.class);
        try {
            regla.run();
        } catch (PrecioNoPermitidoException e) {
            return e.getCampo();
        }
        return null;
    }

    // CD-09: $25.000 hasta el 31-dic y $30.000 desde el 01-ene; cada cargo toma el precio de su mes.
    @Test
    void laMensualidadNuevaRigeDesdeSuFechaYLaAnteriorNoCambia() {
        SeriePrecios mensualidad = serie(precio(1, 25000, "2026-01-01"), precio(2, 30000, "2027-01-01"));

        assertThat(mensualidad.vigenteEn(LocalDate.parse("2026-12-05")).get().valor()).isEqualByComparingTo("25000");
        assertThat(mensualidad.vigenteEn(LocalDate.parse("2027-01-05")).get().valor()).isEqualByComparingTo("30000");
        assertThat(mensualidad.vigente().get().id()).isEqualTo(1);
        assertThat(mensualidad.programados()).extracting(Precio::id).containsExactly(2L);
    }

    // RN-14: el de mañana aparece al cambiar la fecha en hora de Bogotá, sin esperar nada más (CS-10).
    @Test
    void elPrecioProgramadoPasaAVigenteAlCambiarLaFechaDeBogota() {
        RelojAdelantable noche = new RelojAdelantable("2026-12-17T23:30:00");
        SeriePrecios serie = new SeriePrecios(List.of(precio(1, 25000, "2026-01-01"), precio(2, 30000, "2026-12-18")), noche);

        assertThat(serie.vigente().get().id()).isEqualTo(1);
        noche.adelantar(Duration.ofMinutes(45));
        assertThat(serie.vigente().get().id()).isEqualTo(2);
        assertThat(serie.programados()).isEmpty();
        assertThat(serie.anteriores()).extracting(Precio::id).containsExactly(1L);
    }

    @Test
    void antesDelPrimerPrecioNoHayValor() {
        SeriePrecios serie = serie(precio(1, 6000, "2026-12-01"));

        assertThat(serie.vigenteEn(LocalDate.parse("2026-11-30"))).isEmpty();
        assertThat(serie(new Precio[0]).vigente()).isEmpty();
    }

    @Test
    void unPrecioAnuladoNoRigeNiCuentaComoAnterior() {
        SeriePrecios serie = serie(precio(1, 25000, "2026-01-01"), anulado(2, 30000, "2026-06-01"));

        assertThat(serie.vigente().get().id()).isEqualTo(1);
        assertThat(serie.anteriores()).isEmpty();
    }

    // D53(3): el primer precio puede empezar antes de hoy.
    @Test
    void elPrimerPrecioAdmiteFechaPasada() {
        assertThatCode(() -> serie(new Precio[0]).validarAlta(LocalDate.parse("2025-03-05"))).doesNotThrowAnyException();
        assertThatCode(() -> serie(anulado(1, 6000, "2026-12-20")).validarAlta(LocalDate.parse("2025-03-05")))
                .doesNotThrowAnyException();
    }

    @Test
    void losSiguientesRigenDesdeHoyODespues() {
        SeriePrecios serie = serie(precio(1, 6000, "2025-03-05"));

        assertThatCode(() -> serie.validarAlta(LocalDate.parse("2026-12-17"))).doesNotThrowAnyException();
        assertThatCode(() -> serie.validarAlta(LocalDate.parse("2027-01-01"))).doesNotThrowAnyException();
        assertThat(campoDelRechazo(() -> serie.validarAlta(LocalDate.parse("2026-12-16")))).isEqualTo("desde");
    }

    @Test
    void noSePoneOtroPrecioEnLaFechaDeUnoSinAnular() {
        SeriePrecios serie = serie(precio(1, 6000, "2026-12-17"));

        assertThat(campoDelRechazo(() -> serie.validarAlta(LocalDate.parse("2026-12-17")))).isEqualTo("desde");
    }

    // D53(3): la fecha de un precio anulado se vuelve a usar.
    @Test
    void laFechaDeUnPrecioAnuladoSeVuelveAUsar() {
        SeriePrecios serie = serie(precio(1, 6000, "2025-03-05"), anulado(2, 7000, "2027-01-01"));

        assertThatCode(() -> serie.validarAlta(LocalDate.parse("2027-01-01"))).doesNotThrowAnyException();
    }

    // D57(6): con un cambio programado sin anular no se pone otro precio.
    @Test
    void conUnCambioProgramadoNoSePoneOtroPrecio() {
        SeriePrecios serie = serie(precio(1, 6000, "2025-03-05"), precio(2, 7000, "2027-01-01"));

        assertThat(campoDelRechazo(() -> serie.validarAlta(LocalDate.parse("2027-06-01")))).isEqualTo("desde");
        assertThat(campoDelRechazo(() -> serie.validarAlta(LocalDate.parse("2026-12-20")))).isEqualTo("desde");
    }

    // D57(2): se anula lo que no rige todavía; lo que rige o ya pasó se corrige.
    @Test
    void soloSeAnulaUnPrecioQueNoRigeTodavia() {
        Precio rige = precio(1, 6000, "2026-12-17");
        Precio pasado = precio(2, 5000, "2025-03-05");
        Precio futuro = precio(3, 7000, "2027-01-01");
        SeriePrecios serie = serie(pasado, rige, futuro);

        assertThatCode(() -> serie.validarAnulacion(futuro)).doesNotThrowAnyException();
        assertThatThrownBy(() -> serie.validarAnulacion(rige)).isInstanceOf(PrecioNoPermitidoException.class);
        assertThatThrownBy(() -> serie.validarAnulacion(pasado)).isInstanceOf(PrecioNoPermitidoException.class);
        assertThatThrownBy(() -> serie.validarAnulacion(anulado(4, 1000, "2027-02-01")))
                .isInstanceOf(PrecioNoPermitidoException.class);
    }

    @Test
    void soloSeCorrigeUnPrecioQueYaRigeOQuePaso() {
        Precio rige = precio(1, 6000, "2026-12-17");
        Precio pasado = precio(2, 5000, "2025-03-05");
        Precio futuro = precio(3, 7000, "2027-01-01");
        SeriePrecios serie = serie(pasado, rige, futuro);

        assertThatCode(() -> serie.validarCorreccion(rige)).doesNotThrowAnyException();
        assertThatCode(() -> serie.validarCorreccion(pasado)).doesNotThrowAnyException();
        assertThatThrownBy(() -> serie.validarCorreccion(futuro)).isInstanceOf(PrecioNoPermitidoException.class);
        assertThatThrownBy(() -> serie.validarCorreccion(anulado(4, 1000, "2025-02-01")))
                .isInstanceOf(PrecioNoPermitidoException.class);
    }

    @Test
    void unaFilaSeBuscaPorSuId() {
        SeriePrecios serie = serie(precio(1, 6000, "2025-03-05"), anulado(2, 7000, "2027-01-01"));

        assertThat(serie.fila(2L).get().anulado()).isTrue();
        assertThat(serie.fila(9L)).isEmpty();
    }
}

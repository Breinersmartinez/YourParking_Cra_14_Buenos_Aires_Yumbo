package com.example.parking_management.cuenta.dominio;

import com.example.parking_management.cuenta.RelojAdelantable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

// Casos dorados de la generación de cargos (RF-05) sobre el dominio, sin Spring ni base: el «hoy» sale del reloj de
// Bogotá y la mensualidad es de $25.000 salvo que el caso diga otra cosa.
class GeneradorDeCargosTest {

    private final RelojAdelantable reloj = new RelojAdelantable("2026-11-12T10:00:00");
    private final GeneradorDeCargos generador = new GeneradorDeCargos(reloj);

    private static final Anulacion ANULADA = new Anulacion("Marta Ospina", LocalDateTime.parse("2026-11-10T09:15:00"),
            "Se cobró dos veces");

    private static LocalDate dia(String fecha) {
        return LocalDate.parse(fecha);
    }

    private SeriePrecios mensualidad(Precio... filas) {
        return new SeriePrecios(List.of(filas), reloj);
    }

    private SeriePrecios veinticincoMil() {
        return mensualidad(new Precio(1L, BigDecimal.valueOf(25000), dia("2025-01-01"), false));
    }

    private static MotoACobrar mensual(String desde, String baja) {
        return new MotoACobrar(7L, "ABC12D", "AKT negra", List.of(new PlanDeMoto(dia(desde), true)), baja == null ? null : dia(baja));
    }

    private List<LocalDate> fechas(List<CargoNuevo> cargos) {
        return cargos.stream().map(CargoNuevo::fecha).toList();
    }

    // CD-11: día de pago 31, en 2027; el ciclo vuelve al 31 cuando el mes lo tiene.
    @Test
    void elDiaDePago31VuelveAl31CuandoElMesLoTiene() {
        assertThat(GeneradorDeCargos.ciclosDesde(dia("2027-01-31"), dia("2027-04-30")))
                .containsExactly(dia("2027-01-31"), dia("2027-02-28"), dia("2027-03-31"), dia("2027-04-30"));
    }

    // CD-25: día 29, desde el 29-ene en un año común y en uno bisiesto.
    @Test
    void elDiaDePago29SeAjustaEnFebreroComunYBisiesto() {
        assertThat(GeneradorDeCargos.ciclosDesde(dia("2027-01-29"), dia("2027-04-29")))
                .containsExactly(dia("2027-01-29"), dia("2027-02-28"), dia("2027-03-29"), dia("2027-04-29"));
        assertThat(GeneradorDeCargos.ciclosDesde(dia("2028-01-29"), dia("2028-04-29")))
                .containsExactly(dia("2028-01-29"), dia("2028-02-29"), dia("2028-03-29"), dia("2028-04-29"));
    }

    // CD-26: día 30, desde el 30-ene de un año bisiesto.
    @Test
    void elDiaDePago30EnAnioBisiesto() {
        assertThat(GeneradorDeCargos.ciclosDesde(dia("2028-01-30"), dia("2028-04-30")))
                .containsExactly(dia("2028-01-30"), dia("2028-02-29"), dia("2028-03-30"), dia("2028-04-30"));
    }

    // CD-28: plan del día 9 desde el 9-ene-2026 con la app desde el 1-sep; hoy 12-nov. CD-05: tres cargos sin pagos.
    @Test
    void soloGeneraDesdeLaFechaDeInicioYElSaldoEsLaSumaDeLosCargos() {
        List<CargoNuevo> nuevos = generador.faltantes(Optional.of(dia("2026-09-01")), mensual("2026-01-09", null),
                veinticincoMil(), Set.of());

        assertThat(fechas(nuevos)).containsExactly(dia("2026-09-09"), dia("2026-10-09"), dia("2026-11-09"));
        List<Cargo> guardados = new ArrayList<>();
        nuevos.forEach(n -> guardados.add(new Cargo(null, n.idMoto(), TipoDeCargo.MENSUALIDAD, n.fecha(), n.valor(),
                null)));
        assertThat(Saldo.de(guardados, List.of())).isEqualByComparingTo("75000");
    }

    // CD-29: sin la fecha de inicio no se genera ningún cargo.
    @Test
    void sinFechaDeInicioNoGeneraNada() {
        assertThat(generador.faltantes(Optional.empty(), mensual("2026-01-09", null), veinticincoMil(), Set.of()))
                .isEmpty();
    }

    // CD-22: el último cargo es del 9-oct y la app se abre el 12-nov: se genera el del 9-nov y, al abrirla otra vez,
    // ninguno. Si no se abrió desde el 9-sep, se generan los dos omitidos.
    @Test
    void generaLosOmitidosConSuFechaYNoDuplica() {
        Set<LocalDate> existentes = new HashSet<>(Set.of(dia("2026-09-09"), dia("2026-10-09")));
        MotoACobrar moto = mensual("2026-09-09", null);

        List<CargoNuevo> primera = generador.faltantes(Optional.of(dia("2026-09-09")), moto, veinticincoMil(), existentes);
        assertThat(fechas(primera)).containsExactly(dia("2026-11-09"));

        existentes.addAll(fechas(primera));
        assertThat(generador.faltantes(Optional.of(dia("2026-09-09")), moto, veinticincoMil(), existentes)).isEmpty();

        assertThat(fechas(generador.faltantes(Optional.of(dia("2026-09-09")), moto, veinticincoMil(),
                Set.of(dia("2026-09-09"))))).containsExactly(dia("2026-10-09"), dia("2026-11-09"));
    }

    @Test
    void elDiaAntesDelCicloTodaviaNoGeneraNada() {
        reloj.fijar("2026-11-08T23:59:00");

        assertThat(generador.faltantes(Optional.of(dia("2026-09-09")), mensual("2026-09-09", null), veinticincoMil(),
                Set.of(dia("2026-09-09"), dia("2026-10-09")))).isEmpty();
    }

    // CD-12: a las 23:30 del 6-nov en Bogotá ya es 7-nov en UTC, pero el ciclo del día 7 todavía no se genera.
    @Test
    void laFechaDeNegocioEsLaDeBogotaAunqueEnUtcYaSeaOtroDia() {
        reloj.fijar("2026-11-06T23:30:00");

        assertThat(generador.faltantes(Optional.of(dia("2026-09-07")), mensual("2026-09-07", null), veinticincoMil(),
                Set.of(dia("2026-09-07"), dia("2026-10-07")))).isEmpty();
    }

    // CD-27, D56: primer plan desde el 27-dic con hoy 20-dic: sin cargos; el 27-dic se genera el primero.
    @Test
    void unPlanFuturoNoCobraHastaSuFecha() {
        reloj.fijar("2026-12-20T10:00:00");
        MotoACobrar moto = mensual("2026-12-27", null);

        assertThat(generador.faltantes(Optional.of(dia("2026-09-01")), moto, veinticincoMil(), Set.of())).isEmpty();

        reloj.fijar("2026-12-27T08:00:00");
        List<CargoNuevo> nuevos = generador.faltantes(Optional.of(dia("2026-09-01")), moto, veinticincoMil(), Set.of());
        assertThat(fechas(nuevos)).containsExactly(dia("2026-12-27"));
        assertThat(nuevos.get(0).valor()).isEqualByComparingTo("25000");
    }

    // CD-18 sin el pago inicial (llega en BSM-34): alta mensual el 20-nov; ese día se genera el cargo del 20-nov, el
    // 19-dic ninguno más y el 20-dic el siguiente (RF-03).
    @Test
    void elPrimerCicloEsElDiaDelAltaYElSiguienteUnMesDespues() {
        reloj.fijar("2026-11-20T09:00:00");
        MotoACobrar moto = mensual("2026-11-20", null);
        Optional<LocalDate> inicio = Optional.of(dia("2026-09-01"));

        assertThat(fechas(generador.faltantes(inicio, moto, veinticincoMil(), Set.of())))
                .containsExactly(dia("2026-11-20"));

        reloj.fijar("2026-12-19T22:00:00");
        assertThat(generador.faltantes(inicio, moto, veinticincoMil(), Set.of(dia("2026-11-20")))).isEmpty();

        reloj.fijar("2026-12-20T07:00:00");
        assertThat(fechas(generador.faltantes(inicio, moto, veinticincoMil(), Set.of(dia("2026-11-20")))))
                .containsExactly(dia("2026-12-20"));
    }

    // CD-30: baja el 9-oct, la app se abre el 12-nov: se cobra el ciclo del día de la baja y ninguno después.
    @Test
    void elCicloDelDiaDeLaBajaSeCobraYLosSiguientesNo() {
        List<CargoNuevo> nuevos = generador.faltantes(Optional.of(dia("2026-09-09")), mensual("2026-09-09", "2026-10-09"),
                veinticincoMil(), Set.of());

        assertThat(fechas(nuevos)).containsExactly(dia("2026-09-09"), dia("2026-10-09"));
        assertThat(nuevos.stream().map(CargoNuevo::valor).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo("50000");
    }

    // CD-09: cada cargo toma la mensualidad que regía el día de su ciclo.
    @Test
    void cadaCargoTomaLaMensualidadDeSuDia() {
        reloj.fijar("2027-01-20T10:00:00");
        SeriePrecios serie = mensualidad(new Precio(1L, BigDecimal.valueOf(25000), dia("2025-01-01"), false),
                new Precio(2L, BigDecimal.valueOf(30000), dia("2027-01-01"), false));

        List<CargoNuevo> nuevos = generador.faltantes(Optional.of(dia("2026-12-05")), mensual("2026-12-05", null), serie,
                Set.of());

        assertThat(nuevos).extracting(CargoNuevo::fecha).containsExactly(dia("2026-12-05"), dia("2027-01-05"));
        assertThat(nuevos).extracting(CargoNuevo::valor)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(BigDecimal.valueOf(25000), BigDecimal.valueOf(30000));
    }

    // D53(4): sin mensualidad ese día no hay cargo; aparece cuando se pone el precio.
    @Test
    void sinPrecioEseDiaNoHayCargoYApareceAlPonerlo() {
        MotoACobrar moto = mensual("2026-10-09", null);

        assertThat(generador.faltantes(Optional.of(dia("2026-09-01")), moto, mensualidad(), Set.of())).isEmpty();

        SeriePrecios conPrecio = mensualidad(new Precio(1L, BigDecimal.valueOf(25000), dia("2026-11-01"), false));
        assertThat(fechas(generador.faltantes(Optional.of(dia("2026-09-01")), moto, conPrecio, Set.of())))
                .containsExactly(dia("2026-11-09"));
    }

    // RF-03: cada plan cobra hasta antes de que empiece el siguiente; por días no genera cargos hasta I7.
    @Test
    void unPlanCobraHastaAntesDelSiguienteYPorDiasNoGeneraNada() {
        MotoACobrar moto = new MotoACobrar(7L, null, "AKT negra", List.of(new PlanDeMoto(dia("2026-08-09"), true),
                new PlanDeMoto(dia("2026-10-01"), false)), null);

        assertThat(fechas(generador.faltantes(Optional.of(dia("2026-08-01")), moto, veinticincoMil(), Set.of())))
                .containsExactly(dia("2026-08-09"), dia("2026-09-09"));
    }

    // RN-10, D58(1): un cargo anulado sigue en la lista y no suma al saldo.
    @Test
    void elSaldoNoSumaLosCargosAnulados() {
        List<Cargo> cargos = List.of(
                new Cargo(1L, 7L, TipoDeCargo.MENSUALIDAD, dia("2026-09-09"), BigDecimal.valueOf(25000), null),
                new Cargo(2L, 7L, TipoDeCargo.MENSUALIDAD, dia("2026-10-09"), BigDecimal.valueOf(25000), ANULADA));

        assertThat(Saldo.de(cargos, List.of())).isEqualByComparingTo("25000");
        assertThat(Saldo.de(List.of(), List.of())).isEqualByComparingTo("0");
    }
}

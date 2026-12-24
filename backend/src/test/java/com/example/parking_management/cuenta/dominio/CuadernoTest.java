package com.example.parking_management.cuenta.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

// Casos dorados del cuaderno (RF-09, RF-10, RF-38, RN-11, D62) sobre el dominio, sin Spring ni base. Mensualidad de
// $25.000, umbral N = 5 y «Usar la app desde el» 1-ene-2026, salvo donde la prueba diga otra cosa.
class CuadernoTest {

    private static final Optional<LocalDate> DESDE = Optional.of(dia("2026-01-01"));
    private static final int UMBRAL = 5;

    private static LocalDate dia(String fecha) {
        return LocalDate.parse(fecha);
    }

    private static SeriePrecios mensualidad(Precio... precios) {
        List<Precio> filas = new ArrayList<>();
        filas.add(new Precio(1L, BigDecimal.valueOf(25000), dia("2025-01-01"), false));
        filas.addAll(List.of(precios));
        return new SeriePrecios(filas, Clock.fixed(dia("2026-11-20").atStartOfDay(ZoneId.of("America/Bogota"))
                .toInstant(), ZoneId.of("America/Bogota")));
    }

    private static MotoACobrar mensual(long idMoto, String desde) {
        return new MotoACobrar(idMoto, "ABC12D", "Moto roja", List.of(new PlanDeMoto(dia(desde), true)), null);
    }

    private static Cargo cargo(long idMoto, String fecha) {
        return new Cargo(null, idMoto, TipoDeCargo.MENSUALIDAD, dia(fecha), BigDecimal.valueOf(25000), null);
    }

    private static Pago pago(int monto) {
        return new Pago(null, dia("2026-11-09"), BigDecimal.valueOf(monto), MetodoDePago.EFECTIVO, null, "Marta",
                null, "Marta Ospina", LocalDateTime.parse("2026-11-09T10:00:00"), null);
    }

    private static ClienteDelCuaderno cliente(long id, String alias, List<MotoACobrar> motos, List<Cargo> cargos,
            List<Pago> pagos) {
        return new ClienteDelCuaderno(id, alias, null, motos, cargos, pagos);
    }

    // Un cliente con la moto 3, día de pago 9 desde septiembre.
    private static ClienteDelCuaderno delNueve(List<Cargo> cargos, List<Pago> pagos) {
        return cliente(1, "Familia Mora", List.of(mensual(3, "2026-09-09")), cargos, pagos);
    }

    private static Cuaderno.Fila unaFila(ClienteDelCuaderno cliente, String hoy) {
        Cuaderno cuaderno = Cuaderno.de(List.of(cliente), mensualidad(), DESDE, dia(hoy), UMBRAL);
        assertThat(cuaderno.filas()).hasSize(1);
        return cuaderno.filas().get(0);
    }

    private static Cuaderno.Celda celda(Cuaderno.Fila fila, String mes) {
        return fila.celda(YearMonth.parse(mes)).orElseThrow();
    }

    @Test
    void cd04MensualAlDia() {
        Cuaderno.Fila fila = unaFila(delNueve(List.of(cargo(3, "2026-11-09")), List.of(pago(25000))), "2026-11-20");

        assertThat(fila.saldo()).isEqualByComparingTo("0");
        assertThat(celda(fila, "2026-11").estado()).isEqualTo(EstadoDelMes.PAGADO);
        assertThat(fila.atraso()).isNull();
    }

    @Test
    void cd05TresMesesSinPagar() {
        List<Cargo> cargos = List.of(cargo(3, "2026-09-09"), cargo(3, "2026-10-09"), cargo(3, "2026-11-09"));

        Cuaderno.Fila fila = unaFila(delNueve(cargos, List.of()), "2026-11-20");

        assertThat(fila.saldo()).isEqualByComparingTo("75000");
        assertThat(fila.celdas().values()).extracting(Cuaderno.Celda::estado).containsOnly(EstadoDelMes.DEBE);
        assertThat(celda(fila, "2026-09").diasDeAtraso()).isEqualTo(72);
        assertThat(fila.diasDeAtraso()).isEqualTo(72);
        assertThat(fila.atraso()).isEqualTo(Atraso.ATRASADO);
    }

    @Test
    void cd17DebeConOnceDias() {
        Cuaderno.Fila fila = unaFila(delNueve(List.of(cargo(3, "2026-11-09")), List.of()), "2026-11-20");

        Cuaderno.Celda noviembre = celda(fila, "2026-11");
        assertThat(noviembre.estado()).isEqualTo(EstadoDelMes.DEBE);
        assertThat(noviembre.falta()).isEqualByComparingTo("25000");
        assertThat(noviembre.diasDeAtraso()).isEqualTo(11);
    }

    @Test
    void cd24PorCobrarHastaElUmbralYAtrasadoDespues() {
        ClienteDelCuaderno cliente = delNueve(List.of(cargo(3, "2026-11-09")), List.of());

        assertThat(List.of("2026-11-12", "2026-11-14", "2026-11-15", "2026-11-20"))
                .extracting(hoy -> celda(unaFila(cliente, hoy), "2026-11"))
                .extracting(Cuaderno.Celda::diasDeAtraso, Cuaderno.Celda::atraso)
                .containsExactly(
                        tuple(3L, Atraso.POR_COBRAR),
                        tuple(5L, Atraso.POR_COBRAR),
                        tuple(6L, Atraso.ATRASADO),
                        tuple(11L, Atraso.ATRASADO));
    }

    // RN-17: el mismo día de pago debe la mensualidad, pero todavía no está atrasado.
    @Test
    void hoyEsElDiaDePago() {
        Cuaderno.Fila fila = unaFila(delNueve(List.of(cargo(3, "2026-11-09")), List.of()), "2026-11-09");

        assertThat(celda(fila, "2026-11")).extracting(Cuaderno.Celda::estado, Cuaderno.Celda::diasDeAtraso,
                Cuaderno.Celda::atraso).containsExactly(EstadoDelMes.DEBE, 0L, Atraso.POR_COBRAR);
    }

    @Test
    void cd14PagaTresMesesYLosDosSiguientesSalenAdelantados() {
        Cuaderno cuaderno = Cuaderno.de(List.of(delNueve(List.of(cargo(3, "2026-11-09")), List.of(pago(75000)))),
                mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        Cuaderno.Fila fila = cuaderno.filas().get(0);
        assertThat(fila.saldo()).isEqualByComparingTo("-50000");
        assertThat(celda(fila, "2026-11").estado()).isEqualTo(EstadoDelMes.PAGADO);
        assertThat(celda(fila, "2026-12").estado()).isEqualTo(EstadoDelMes.ADELANTADO);
        assertThat(celda(fila, "2027-01").estado()).isEqualTo(EstadoDelMes.ADELANTADO);
        assertThat(fila.celda(YearMonth.parse("2027-02"))).isEmpty();
        assertThat(cuaderno.meses()).endsWith(YearMonth.parse("2027-01"));
    }

    // CD-14, segunda parte: generados los dos ciclos, quedan PAGADO y el saldo es cero.
    @Test
    void cd14AlGenerarseLosCiclosQuedanPagados() {
        List<Cargo> cargos = List.of(cargo(3, "2026-11-09"), cargo(3, "2026-12-09"), cargo(3, "2027-01-09"));

        Cuaderno.Fila fila = unaFila(delNueve(cargos, List.of(pago(75000))), "2027-01-10");

        assertThat(fila.saldo()).isEqualByComparingTo("0");
        assertThat(fila.celdas().values()).extracting(Cuaderno.Celda::estado).containsOnly(EstadoDelMes.PAGADO);
    }

    // D62(2): lo que no alcanza para un mes entero sigue a favor, sin ADELANTADO.
    @Test
    void loPagadoDeMasQueNoAlcanzaQuedaAFavor() {
        Cuaderno cuaderno = Cuaderno.de(List.of(delNueve(List.of(cargo(3, "2026-11-09")), List.of(pago(60000)))),
                mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        Cuaderno.Fila fila = cuaderno.filas().get(0);
        assertThat(fila.saldo()).isEqualByComparingTo("-35000");
        assertThat(celda(fila, "2026-12").estado()).isEqualTo(EstadoDelMes.ADELANTADO);
        assertThat(fila.celda(YearMonth.parse("2027-01"))).isEmpty();
        assertThat(cuaderno.meses()).endsWith(YearMonth.parse("2026-12"));
    }

    // RN-09: el mes adelantado se mide con el precio que regirá ese día, no con el de hoy.
    @Test
    void elAdelantoUsaElPrecioProgramado() {
        SeriePrecios conAlza = mensualidad(new Precio(2L, BigDecimal.valueOf(30000), dia("2027-01-01"), false));
        List<Cargo> cargos = List.of(cargo(3, "2026-11-09"));

        Cuaderno alcanza = Cuaderno.de(List.of(delNueve(cargos, List.of(pago(80000)))), conAlza, DESDE,
                dia("2026-11-20"), UMBRAL);
        Cuaderno noAlcanza = Cuaderno.de(List.of(delNueve(cargos, List.of(pago(79000)))), conAlza, DESDE,
                dia("2026-11-20"), UMBRAL);

        assertThat(celda(alcanza.filas().get(0), "2027-01").estado()).isEqualTo(EstadoDelMes.ADELANTADO);
        assertThat(noAlcanza.filas().get(0).celda(YearMonth.parse("2027-01"))).isEmpty();
    }

    // Un ciclo que cae más tarde en el mes en curso también se puede pagar por adelantado.
    @Test
    void elMesEnCursoSinMensualidadTodaviaPuedeSalirAdelantado() {
        ClienteDelCuaderno cliente = cliente(1, "Familia Mora", List.of(mensual(3, "2026-10-28")),
                List.of(cargo(3, "2026-10-28")), List.of(pago(50000)));

        Cuaderno.Fila fila = unaFila(cliente, "2026-11-20");

        assertThat(celda(fila, "2026-10").estado()).isEqualTo(EstadoDelMes.PAGADO);
        assertThat(celda(fila, "2026-11").estado()).isEqualTo(EstadoDelMes.ADELANTADO);
    }

    // D62(1), D62(8): la moto del 9 está cubierta y la del 20 no; la fila se ordena por el 9 y el atraso cuenta
    // desde el 20.
    @Test
    void dosMotosConDiasDePagoDistintos() {
        ClienteDelCuaderno ruiz = cliente(1, "Hermanos Ruiz",
                List.of(mensual(3, "2026-11-09"), mensual(8, "2026-11-20")),
                List.of(cargo(3, "2026-11-09"), cargo(8, "2026-11-20")), List.of(pago(25000)));
        ClienteDelCuaderno abril = cliente(2, "Abril", List.of(mensual(4, "2026-11-09")),
                List.of(cargo(4, "2026-11-09")), List.of(pago(25000)));
        ClienteDelCuaderno ana = cliente(3, "Ana", List.of(mensual(5, "2026-11-15")),
                List.of(cargo(5, "2026-11-15")), List.of(pago(25000)));

        Cuaderno cuaderno = Cuaderno.de(List.of(ana, ruiz, abril), mensualidad(), DESDE, dia("2026-11-25"), UMBRAL);

        assertThat(cuaderno.filas()).extracting(Cuaderno.Fila::alias).containsExactly("Abril", "Hermanos Ruiz", "Ana");
        Cuaderno.Fila fila = cuaderno.filas().get(1);
        assertThat(fila.diasDePago()).containsExactly(9, 20);
        Cuaderno.Celda noviembre = celda(fila, "2026-11");
        assertThat(noviembre.estado()).isEqualTo(EstadoDelMes.PARCIAL);
        assertThat(noviembre.falta()).isEqualByComparingTo("25000");
        assertThat(noviembre.diasDeAtraso()).isEqualTo(5);
        assertThat(fila.diasDeAtraso()).isEqualTo(5);
        assertThat(fila.atraso()).isEqualTo(Atraso.POR_COBRAR);
    }

    // D62(8): la deuda de marzo queda fuera de los seis meses, pero el atraso de la fila cuenta desde ella.
    @Test
    void laDeudaViejaFueraDeLosMesesCuentaEnLaFila() {
        List<Cargo> cargos = new ArrayList<>();
        for (int mes = 3; mes <= 11; mes++) {
            cargos.add(cargo(3, String.format("2026-%02d-09", mes)));
        }
        ClienteDelCuaderno cliente = cliente(1, "Familia Mora", List.of(mensual(3, "2026-03-09")), cargos, List.of());

        Cuaderno cuaderno = Cuaderno.de(List.of(cliente), mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        assertThat(cuaderno.meses()).startsWith(YearMonth.parse("2026-06"));
        Cuaderno.Fila fila = cuaderno.filas().get(0);
        assertThat(fila.diasDeAtraso()).isEqualTo(256);
        assertThat(celda(fila, "2026-11").diasDeAtraso()).isEqualTo(11);
        assertThat(fila.saldo()).isEqualByComparingTo("225000");
    }

    // RN-10: un pago anulado no cubre nada.
    @Test
    void elPagoAnuladoNoCubre() {
        Pago anulado = new Pago(null, dia("2026-11-09"), BigDecimal.valueOf(25000), MetodoDePago.EFECTIVO, null,
                "Marta", null, "Marta Ospina", LocalDateTime.parse("2026-11-09T10:00:00"),
                new Anulacion("Marta Ospina", LocalDateTime.parse("2026-11-10T09:00:00"), "Se anotó dos veces"));

        Cuaderno.Fila fila = unaFila(delNueve(List.of(cargo(3, "2026-11-09")), List.of(anulado)), "2026-11-20");

        assertThat(celda(fila, "2026-11").estado()).isEqualTo(EstadoDelMes.DEBE);
        assertThat(fila.saldo()).isEqualByComparingTo("25000");
    }

    // RN-15, D62(3): sin plan mensual no sale; de baja, solo mientras deba o tenga a favor.
    @Test
    void quienesSalenEnElCuaderno() {
        MotoACobrar porDias = new MotoACobrar(4L, null, "Moto azul", List.of(new PlanDeMoto(dia("2026-10-01"), false)),
                null);
        MotoACobrar deBaja = new MotoACobrar(5L, null, "Moto gris", List.of(new PlanDeMoto(dia("2026-09-15"), true)),
                dia("2026-10-31"));
        List<ClienteDelCuaderno> clientes = List.of(
                delNueve(List.of(), List.of()),
                cliente(2, "Julián", List.of(porDias), List.of(), List.of()),
                new ClienteDelCuaderno(3L, "Hermanos Ruiz", dia("2026-10-31"), List.of(deBaja),
                        List.of(cargo(5, "2026-10-15")), List.of()),
                new ClienteDelCuaderno(4L, "Abril", dia("2026-10-31"), List.of(deBaja),
                        List.of(cargo(5, "2026-10-15")), List.of(pago(25000))),
                new ClienteDelCuaderno(5L, "Ana", dia("2026-10-31"), List.of(deBaja),
                        List.of(cargo(5, "2026-10-15")), List.of(pago(50000))));

        Cuaderno cuaderno = Cuaderno.de(clientes, mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        assertThat(cuaderno.filas()).extracting(Cuaderno.Fila::alias)
                .containsExactly("Familia Mora", "Ana", "Hermanos Ruiz");
        assertThat(cuaderno.filas().get(1).saldo()).isEqualByComparingTo("-25000");
        assertThat(cuaderno.filas().get(2).diasDePago()).containsExactly(15);
    }

    // D63(11): quien pasó de mensual a por días sale solo mientras deba o tenga a favor; una mensualidad que empieza
    // después ya cuenta; una moto de baja no, aunque su cliente siga activo.
    @Test
    void quienDejaLaMensualidadSaleSoloConSaldo() {
        List<PlanDeMoto> pasoAPorDias = List.of(new PlanDeMoto(dia("2026-08-12"), true),
                new PlanDeMoto(dia("2026-10-01"), false));
        List<ClienteDelCuaderno> clientes = List.of(
                cliente(1, "Óscar", List.of(new MotoACobrar(6L, null, "Moto roja", pasoAPorDias, null)),
                        List.of(cargo(6, "2026-08-12"), cargo(6, "2026-09-12")), List.of(pago(50000))),
                cliente(2, "Zoila", List.of(new MotoACobrar(7L, null, "Moto azul", pasoAPorDias, null)),
                        List.of(cargo(7, "2026-08-12"), cargo(7, "2026-09-12")), List.of(pago(25000))),
                cliente(3, "Abril", List.of(new MotoACobrar(8L, null, "Moto gris", pasoAPorDias, null)),
                        List.of(cargo(8, "2026-08-12"), cargo(8, "2026-09-12")), List.of(pago(75000))),
                cliente(4, "Luz Dary", List.of(mensual(9, "2026-12-28")), List.of(), List.of()),
                cliente(5, "Ana", List.of(new MotoACobrar(10L, null, "Moto negra",
                                List.of(new PlanDeMoto(dia("2026-09-15"), true)), dia("2026-10-31"))),
                        List.of(cargo(10, "2026-09-15"), cargo(10, "2026-10-15")), List.of(pago(50000))));

        Cuaderno cuaderno = Cuaderno.de(clientes, mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        assertThat(cuaderno.filas()).extracting(Cuaderno.Fila::alias).containsExactly("Luz Dary", "Abril", "Zoila");
        assertThat(cuaderno.filas()).extracting(Cuaderno.Fila::saldo).extracting(BigDecimal::intValue)
                .containsExactly(0, -25000, 25000);
    }

    // D63(8), D63(9): un mes sin mensualidad, desde el en curso, dice cuándo vence la siguiente; con el día 31, el
    // último del mes; un plan que empieza el mes siguiente no vence este; después de la baja no vence nada. Don Efraín
    // pagó diciembre por adelantado, así que diciembre sale en el cuaderno.
    @Test
    void elMesSinMensualidadDiceCuandoVence() {
        MotoACobrar deBaja = new MotoACobrar(5L, null, "Moto gris", List.of(new PlanDeMoto(dia("2026-09-28"), true)),
                dia("2026-11-15"));
        List<ClienteDelCuaderno> clientes = List.of(
                cliente(1, "Don Efraín", List.of(mensual(1, "2026-09-01")),
                        List.of(cargo(1, "2026-09-01"), cargo(1, "2026-10-01"), cargo(1, "2026-11-01")),
                        List.of(pago(100000))),
                cliente(2, "Luz Dary", List.of(mensual(2, "2026-09-28")),
                        List.of(cargo(2, "2026-09-28"), cargo(2, "2026-10-28")), List.of(pago(50000))),
                cliente(3, "Abril", List.of(mensual(3, "2026-08-31")),
                        List.of(cargo(3, "2026-08-31"), cargo(3, "2026-09-30"), cargo(3, "2026-10-31")),
                        List.of(pago(75000))),
                cliente(4, "Óscar", List.of(mensual(4, "2026-12-28")), List.of(), List.of()),
                new ClienteDelCuaderno(5L, "Zoila", dia("2026-11-15"), List.of(deBaja),
                        List.of(cargo(5, "2026-09-28"), cargo(5, "2026-10-28")), List.of(pago(25000))));

        Cuaderno cuaderno = Cuaderno.de(clientes, mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        assertThat(cuaderno.meses()).endsWith(YearMonth.parse("2026-11"), YearMonth.parse("2026-12"));
        Map<String, Cuaderno.Fila> filas = cuaderno.filas().stream()
                .collect(Collectors.toMap(Cuaderno.Fila::alias, f -> f));
        YearMonth octubre = YearMonth.parse("2026-10");
        YearMonth noviembre = YearMonth.parse("2026-11");
        YearMonth diciembre = YearMonth.parse("2026-12");
        assertThat(filas.get("Don Efraín").vence(diciembre)).isEmpty();
        assertThat(filas.get("Luz Dary").vence(octubre)).isEmpty();
        assertThat(filas.get("Luz Dary").vence(noviembre)).contains(dia("2026-11-28"));
        assertThat(filas.get("Luz Dary").vence(diciembre)).contains(dia("2026-12-28"));
        assertThat(filas.get("Abril").vence(noviembre)).contains(dia("2026-11-30"));
        assertThat(filas.get("Óscar").vence(noviembre)).isEmpty();
        assertThat(filas.get("Óscar").vence(diciembre)).contains(dia("2026-12-28"));
        assertThat(filas.get("Zoila").baja()).isEqualTo(dia("2026-11-15"));
        assertThat(filas.get("Zoila").vence(noviembre)).isEmpty();
        assertThat(filas.get("Luz Dary").baja()).isNull();
    }

    // D62(4): a igual día de pago, el alias en orden alfabético del español, con la tilde junto a su letra.
    @Test
    void aIgualDiaElAliasVaEnOrdenAlfabetico() {
        List<ClienteDelCuaderno> clientes = List.of(
                cliente(1, "Zoila", List.of(mensual(3, "2026-11-09")), List.of(), List.of()),
                cliente(2, "Ángela", List.of(mensual(4, "2026-11-09")), List.of(), List.of()),
                cliente(3, "abril", List.of(mensual(5, "2026-11-09")), List.of(), List.of()));

        Cuaderno cuaderno = Cuaderno.de(clientes, mensualidad(), DESDE, dia("2026-11-20"), UMBRAL);

        assertThat(cuaderno.filas()).extracting(Cuaderno.Fila::alias).containsExactly("abril", "Ángela", "Zoila");
    }

    // D58(7), D58(8), D62(7): el mes en curso y los cinco anteriores, ninguno antes de «Usar la app desde el».
    @Test
    void losMesesDelCuaderno() {
        List<ClienteDelCuaderno> clientes = List.of(delNueve(List.of(), List.of()));
        LocalDate hoy = dia("2026-11-20");

        assertThat(Cuaderno.de(clientes, mensualidad(), DESDE, hoy, UMBRAL).meses()).extracting(YearMonth::toString)
                .containsExactly("2026-06", "2026-07", "2026-08", "2026-09", "2026-10", "2026-11");
        assertThat(Cuaderno.de(clientes, mensualidad(), Optional.of(dia("2026-09-15")), hoy, UMBRAL).meses())
                .extracting(YearMonth::toString).containsExactly("2026-09", "2026-10", "2026-11");
        assertThat(Cuaderno.de(clientes, mensualidad(), Optional.empty(), hoy, UMBRAL).meses()).isEmpty();
    }
}

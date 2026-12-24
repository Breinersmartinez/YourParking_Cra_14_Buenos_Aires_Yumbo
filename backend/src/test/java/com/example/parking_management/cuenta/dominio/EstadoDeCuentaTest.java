package com.example.parking_management.cuenta.dominio;

import com.example.parking_management.cuenta.RelojAdelantable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

// Casos dorados de los pagos (RF-06, RF-10, RN-06 a RN-08, RN-11) sobre el dominio, sin Spring ni base. Mensualidad de
// $25.000; la moto 3 se registró antes que la 8.
class EstadoDeCuentaTest {

    private static final LocalDate HOY = LocalDate.parse("2026-11-20");

    private static final Anulacion ANULADA = new Anulacion("Marta Ospina", LocalDateTime.parse("2026-11-20T09:15:00"),
            "Se anotó dos veces");

    private static LocalDate dia(String fecha) {
        return LocalDate.parse(fecha);
    }

    private static Cargo cargo(long id, long idMoto, String fecha) {
        return new Cargo(id, idMoto, TipoDeCargo.MENSUALIDAD, dia(fecha), BigDecimal.valueOf(25000), null);
    }

    private static Pago pago(String fecha, int monto) {
        return new Pago(null, dia(fecha), BigDecimal.valueOf(monto), MetodoDePago.EFECTIVO, null, "Marta", null,
                "Marta Ospina", LocalDateTime.parse(fecha + "T10:00:00"), null);
    }

    private static List<EstadoDelMes> estados(EstadoDeCuenta cuenta) {
        return cuenta.cargos().stream().map(EstadoDeCuenta.CargoCubierto::estado).toList();
    }

    @Test
    void cd04MensualAlDia() {
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(1, 3, "2026-11-09")), List.of(pago("2026-11-09", 25000)), HOY);

        assertThat(cuenta.saldo()).isEqualByComparingTo("0");
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.PAGADO);
    }

    @Test
    void cd05TresCargosSinPagos() {
        List<Cargo> cargos = List.of(cargo(3, 3, "2026-11-09"), cargo(2, 3, "2026-10-09"), cargo(1, 3, "2026-09-09"));

        EstadoDeCuenta cuenta = EstadoDeCuenta.de(cargos, List.of(), HOY);

        assertThat(cuenta.saldo()).isEqualByComparingTo("75000");
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.DEBE, EstadoDelMes.DEBE, EstadoDelMes.DEBE);
    }

    // RN-07: lo que sobra queda a favor y cubre el cargo que se genere después.
    @Test
    void cd06DebeTresMesesYPagaCienMil() {
        List<Cargo> cargos = new ArrayList<>(List.of(cargo(3, 3, "2026-11-09"), cargo(2, 3, "2026-10-09"),
                cargo(1, 3, "2026-09-09")));
        List<Pago> pagos = List.of(pago("2026-11-20", 100000));

        EstadoDeCuenta antes = EstadoDeCuenta.de(cargos, pagos, HOY);
        assertThat(estados(antes)).containsOnly(EstadoDelMes.PAGADO);
        assertThat(antes.saldo()).isEqualByComparingTo("-25000");

        cargos.add(0, cargo(4, 3, "2026-12-09"));
        EstadoDeCuenta despues = EstadoDeCuenta.de(cargos, pagos, dia("2026-12-09"));
        assertThat(estados(despues)).containsOnly(EstadoDelMes.PAGADO);
        assertThat(despues.saldo()).isEqualByComparingTo("0");
    }

    // RN-08: lo que falta sigue como deuda.
    @Test
    void cd07PagoParcial() {
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(1, 3, "2026-11-09")), List.of(pago("2026-11-12", 20000)), HOY);

        assertThat(cuenta.saldo()).isEqualByComparingTo("5000");
        EstadoDeCuenta.CargoCubierto mes = cuenta.cargos().get(0);
        assertThat(mes.estado()).isEqualTo(EstadoDelMes.PARCIAL);
        assertThat(mes.falta()).isEqualByComparingTo("5000");
        assertThat(mes.diasDeAtraso()).isEqualTo(11);
    }

    // RF-10: lo pagado por adelantado cubre los dos ciclos siguientes cuando se generan.
    @Test
    void cd14PagaTresMesesConElCicloActualSinPagar() {
        List<Cargo> cargos = new ArrayList<>(List.of(cargo(1, 3, "2026-11-09")));
        List<Pago> pagos = List.of(pago("2026-11-12", 75000));

        EstadoDeCuenta hoy = EstadoDeCuenta.de(cargos, pagos, HOY);
        assertThat(estados(hoy)).containsExactly(EstadoDelMes.PAGADO);
        assertThat(hoy.saldo()).isEqualByComparingTo("-50000");

        cargos.addAll(0, List.of(cargo(3, 3, "2027-01-09"), cargo(2, 3, "2026-12-09")));
        EstadoDeCuenta enEnero = EstadoDeCuenta.de(cargos, pagos, dia("2027-01-09"));
        assertThat(estados(enEnero)).containsOnly(EstadoDelMes.PAGADO);
        assertThat(enEnero.saldo()).isEqualByComparingTo("0");
    }

    // RN-17: el atraso se cuenta desde el día de pago, sin recargo.
    @Test
    void cd17DebeConOnceDiasDeAtraso() {
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(1, 3, "2026-11-09")), List.of(), HOY);

        EstadoDeCuenta.CargoCubierto mes = cuenta.cargos().get(0);
        assertThat(mes.estado()).isEqualTo(EstadoDelMes.DEBE);
        assertThat(mes.falta()).isEqualByComparingTo("25000");
        assertThat(mes.diasDeAtraso()).isEqualTo(11);
    }

    // RN-17: pagar el 20 el ciclo del 9 no mueve el día de pago; el pago no entra en la generación de cargos.
    @Test
    void cd19PagarTardeNoMueveElDiaDePago() {
        RelojAdelantable reloj = new RelojAdelantable("2026-11-12T10:00:00");
        MotoACobrar moto = new MotoACobrar(3L, "ABC12D", "AKT negra", List.of(new PlanDeMoto(dia("2026-10-09"), true)), null);
        SeriePrecios mensualidad = new SeriePrecios(List.of(new Precio(1L, BigDecimal.valueOf(25000), dia("2025-01-01"), false)), reloj);

        List<CargoNuevo> nuevos = new GeneradorDeCargos(reloj).faltantes(Optional.of(dia("2026-10-01")), moto, mensualidad, Set.of());

        assertThat(nuevos).extracting(CargoNuevo::fecha).containsExactly(dia("2026-10-09"), dia("2026-11-09"));
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(2, 3, "2026-11-09"), cargo(1, 3, "2026-10-09")),
                List.of(pago("2026-10-20", 25000)), dia("2026-11-12"));
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.DEBE, EstadoDelMes.PAGADO);
        assertThat(cuenta.cargos().get(0).diasDeAtraso()).isEqualTo(3);
    }

    // D58(2), D60(4): el pago es del cliente; cubre el cargo más antiguo de cualquiera de sus motos y, a igual fecha,
    // el de la moto registrada antes, aunque llegue en otro orden.
    @Test
    void aIgualFechaCubrePrimeroLaMotoRegistradaAntes() {
        List<Cargo> cargos = List.of(cargo(4, 8, "2026-11-09"), cargo(3, 3, "2026-11-09"), cargo(2, 8, "2026-10-20"));

        EstadoDeCuenta cuenta = EstadoDeCuenta.de(cargos, List.of(pago("2026-11-20", 50000)), HOY);

        assertThat(cuenta.cargos()).extracting(c -> c.cargo().id()).containsExactly(4L, 3L, 2L);
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.DEBE, EstadoDelMes.PAGADO, EstadoDelMes.PAGADO);
    }

    // RN-10, D58(1): un pago anulado no cubre nada y un cargo anulado no se lista ni se cubre.
    @Test
    void losAnuladosNoCuentan() {
        Cargo anulado = new Cargo(1L, 3L, TipoDeCargo.MENSUALIDAD, dia("2026-10-09"), BigDecimal.valueOf(25000),
                ANULADA);
        Pago pagoAnulado = new Pago(1L, dia("2026-10-09"), BigDecimal.valueOf(25000), MetodoDePago.EFECTIVO, null,
                "Marta", null, "Marta Ospina", LocalDateTime.parse("2026-10-09T10:00:00"), ANULADA);

        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(2, 3, "2026-11-09"), anulado),
                List.of(pagoAnulado, pago("2026-11-09", 20000)), HOY);

        assertThat(cuenta.cargos()).extracting(c -> c.cargo().id()).containsExactly(2L);
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.PARCIAL);
        assertThat(cuenta.saldo()).isEqualByComparingTo("5000");
    }

    // CD-08: el pago de $25.000 anulado deja otra vez la deuda de $25.000.
    @Test
    void cd08PagoAnuladoDevuelveElSaldo() {
        Pago anulado = new Pago(1L, dia("2026-11-09"), BigDecimal.valueOf(25000), MetodoDePago.EFECTIVO, null,
                "Marta", null, "Marta Ospina", LocalDateTime.parse("2026-11-09T10:00:00"), ANULADA);

        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(1, 3, "2026-11-09")), List.of(anulado), HOY);

        assertThat(cuenta.saldo()).isEqualByComparingTo("25000");
        assertThat(estados(cuenta)).containsExactly(EstadoDelMes.DEBE);
    }

    // D58(1): la mensualidad del 9-oct estaba pagada; al anularla, lo pagado cubre la del 9-nov y, sin otra, queda a
    // favor.
    @Test
    void unaMensualidadPagadaQueSeAnulaPasaLoPagadoALaSiguiente() {
        Cargo octubreAnulado = new Cargo(1L, 3L, TipoDeCargo.MENSUALIDAD, dia("2026-10-09"),
                BigDecimal.valueOf(25000), ANULADA);
        List<Pago> pagos = List.of(pago("2026-10-09", 25000));

        EstadoDeCuenta conNoviembre = EstadoDeCuenta.de(List.of(cargo(2, 3, "2026-11-09"), octubreAnulado), pagos, HOY);
        EstadoDeCuenta sinOtra = EstadoDeCuenta.de(List.of(octubreAnulado), pagos, HOY);

        assertThat(estados(conNoviembre)).containsExactly(EstadoDelMes.PAGADO);
        assertThat(conNoviembre.saldo()).isEqualByComparingTo("0");
        assertThat(sinOtra.cargos()).isEmpty();
        assertThat(sinOtra.saldo()).isEqualByComparingTo("-25000");
    }

    // El día de pago mismo cuenta con 0 días de atraso.
    @Test
    void elDiaDePagoMismoVaConCeroDias() {
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(List.of(cargo(1, 3, "2026-11-20")), List.of(), HOY);

        assertThat(cuenta.cargos().get(0).diasDeAtraso()).isZero();
    }
}

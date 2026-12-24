package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Qué cubre lo pagado: la suma de los pagos válidos cubre los cargos válidos del más antiguo al más nuevo y, a igual
// fecha, primero el de la moto registrada antes (RN-07, RN-08, D58(2), D60(4)). Nada de esto se guarda: anular un pago
// o un cargo rehace el cálculo (D58(1)). Lo que sobra queda a favor en el saldo; no proyecta meses (D60(6)).
public record EstadoDeCuenta(List<CargoCubierto> cargos, BigDecimal saldo) {

    // PARCIAL y DEBE llevan lo que falta y los días desde la fecha del cargo hasta hoy, sin recargo (RN-11, RN-17).
    public record CargoCubierto(Cargo cargo, EstadoDelMes estado, BigDecimal falta, long diasDeAtraso) {
    }

    // Devuelve los cargos válidos en el orden en que llegaron; los anulados no se listan.
    public static EstadoDeCuenta de(List<Cargo> cargos, List<Pago> pagos, LocalDate hoy) {
        List<Cargo> validos = cargos.stream().filter(c -> !c.anulado()).toList();
        Map<Cargo, CargoCubierto> cubiertos = new HashMap<>();
        BigDecimal queda = Saldo.pagado(pagos);
        for (Cargo cargo : validos.stream()
                .sorted(Comparator.comparing(Cargo::fecha).thenComparing(Cargo::idMoto)).toList()) {
            BigDecimal cubre = queda.min(cargo.valor());
            queda = queda.subtract(cubre);
            cubiertos.put(cargo, cubierto(cargo, cargo.valor().subtract(cubre), hoy));
        }
        return new EstadoDeCuenta(validos.stream().map(cubiertos::get).toList(), Saldo.de(cargos, pagos));
    }

    private static CargoCubierto cubierto(Cargo cargo, BigDecimal falta, LocalDate hoy) {
        if (falta.signum() == 0) {
            return new CargoCubierto(cargo, EstadoDelMes.PAGADO, BigDecimal.ZERO, 0);
        }
        EstadoDelMes estado = falta.compareTo(cargo.valor()) < 0 ? EstadoDelMes.PARCIAL : EstadoDelMes.DEBE;
        return new CargoCubierto(cargo, estado, falta, ChronoUnit.DAYS.between(cargo.fecha(), hoy));
    }
}

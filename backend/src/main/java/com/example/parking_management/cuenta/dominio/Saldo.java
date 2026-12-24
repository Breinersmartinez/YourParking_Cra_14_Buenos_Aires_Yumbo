package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.util.List;

// RN-06, CD-05: saldo = cargos válidos − pagos válidos; los anulados no cuentan (RN-10). Positivo es deuda y negativo,
// a favor (RN-07). Este cálculo no escribe nada ni guarda el estado de ningún mes.
public final class Saldo {

    private Saldo() {
    }

    public static BigDecimal de(List<Cargo> cargos, List<Pago> pagos) {
        BigDecimal cobrado = cargos.stream().filter(c -> !c.anulado()).map(Cargo::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return cobrado.subtract(pagado(pagos));
    }

    static BigDecimal pagado(List<Pago> pagos) {
        return pagos.stream().filter(p -> !p.anulado()).map(Pago::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

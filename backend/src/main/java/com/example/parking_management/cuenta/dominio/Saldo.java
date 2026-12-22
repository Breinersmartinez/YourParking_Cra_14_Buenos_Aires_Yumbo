package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.util.List;

// RN-06, CD-05: lo que debe el cliente es la suma de sus cargos válidos; los anulados no cuentan (RN-10). Los pagos
// restan desde BSM-30; este cálculo no escribe nada ni guarda el estado de ningún mes.
public final class Saldo {

    private Saldo() {
    }

    public static BigDecimal de(List<Cargo> cargos) {
        return cargos.stream().filter(c -> !c.anulado()).map(Cargo::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

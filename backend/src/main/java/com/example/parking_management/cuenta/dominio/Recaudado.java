package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.text.Collator;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// RF-27, CD-23: lo recaudado en un mes, por persona que recibió el dinero y en total. Solo cuentan los pagos válidos
// con fecha en ese mes (RN-10). Quien no recibió nada no sale. No separa por método ni por canal (eso es de I5).
public record Recaudado(YearMonth mes, BigDecimal total, List<PorPersona> porPersona) {

    // Por nombre, en orden alfabético del español: «Álvaro» va con la A.
    private static final Collator ALFABETICO = Collator.getInstance(Locale.forLanguageTag("es-CO"));

    public record PorPersona(Long idReceptor, String nombre, BigDecimal total) {
    }

    public static Recaudado de(YearMonth mes, List<PagoRecibido> pagos) {
        List<PagoRecibido> delMes = pagos.stream()
                .filter(p -> !p.anulado() && YearMonth.from(p.fecha()).equals(mes)).toList();
        Map<Long, List<PagoRecibido>> porReceptor = delMes.stream()
                .collect(Collectors.groupingBy(PagoRecibido::idReceptor));
        List<PorPersona> personas = porReceptor.values().stream()
                .map(suyos -> new PorPersona(suyos.get(0).idReceptor(), suyos.get(0).nombre(), suma(suyos)))
                .sorted(Comparator.comparing(PorPersona::nombre, ALFABETICO))
                .toList();
        return new Recaudado(mes, suma(delMes), personas);
    }

    private static BigDecimal suma(List<PagoRecibido> pagos) {
        return pagos.stream().map(PagoRecibido::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

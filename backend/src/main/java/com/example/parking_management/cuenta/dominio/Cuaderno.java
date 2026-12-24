package com.example.parking_management.cuenta.dominio;

import java.math.BigDecimal;
import java.text.Collator;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// RF-09, D62: la cuadrícula del cuaderno digital, una fila por cliente y una celda por mes (RN-11). Lo cubierto sale de
// EstadoDeCuenta; lo que sobra se reparte sobre los ciclos que aún no tienen cargo para marcar los meses ADELANTADO
// (D62(2), CD-14). El atraso es una etiqueta sin recargo (RF-38). En un mes sin mensualidades, desde el en curso, dice
// cuándo vence la siguiente (D63(8), D63(9)). No genera ni guarda cargos.
public record Cuaderno(List<YearMonth> meses, List<Fila> filas) {

    // D58(7), D62(7): el mes en curso y los cinco anteriores.
    private static final int MESES_ATRAS = 5;

    // D62(4): orden alfabético del español, para que «Ángela» vaya con la A y no después de la Z.
    private static final Collator ALFABETICO = Collator.getInstance(Locale.forLanguageTag("es-CO"));

    // diasDeAtraso y atraso son de la mensualidad sin pagar más antigua de cualquier moto, aunque quede fuera de los
    // meses (D62(8)); sin deuda, atraso es nulo. Las celdas solo están en los meses que tienen algo; vencen, solo en
    // los meses sin celda cuyo día de pago aún no llega. Baja es la del cliente, o nula.
    public record Fila(Long idCliente, String alias, LocalDate baja, List<Integer> diasDePago, BigDecimal saldo,
                       long diasDeAtraso, Atraso atraso, Map<YearMonth, Celda> celdas,
                       Map<YearMonth, LocalDate> vencen) {

        public Optional<Celda> celda(YearMonth mes) {
            return Optional.ofNullable(celdas.get(mes));
        }

        public Optional<LocalDate> vence(YearMonth mes) {
            return Optional.ofNullable(vencen.get(mes));
        }
    }

    // PAGADO y ADELANTADO no llevan atraso.
    public record Celda(EstadoDelMes estado, BigDecimal falta, long diasDeAtraso, Atraso atraso) {
    }

    public static Cuaderno de(List<ClienteDelCuaderno> clientes, SeriePrecios mensualidad,
            Optional<LocalDate> cuentaDesde, LocalDate hoy, int umbral) {
        Map<ClienteDelCuaderno, Fila> sinVencimientos = new LinkedHashMap<>();
        clientes.forEach(c -> filaSiVa(c, mensualidad, cuentaDesde, hoy, umbral)
                .ifPresent(f -> sinVencimientos.put(c, f)));
        List<YearMonth> meses = meses(List.copyOf(sinVencimientos.values()), cuentaDesde, hoy);
        List<Fila> filas = sinVencimientos.entrySet().stream()
                .map(e -> conVencimientos(e.getKey(), e.getValue(), meses, cuentaDesde, hoy))
                .sorted(Comparator.comparing((Fila f) -> f.diasDePago().isEmpty() ? 32 : f.diasDePago().get(0))
                        .thenComparing(Fila::alias, ALFABETICO)
                        .thenComparing(Fila::idCliente))
                .toList();
        return new Cuaderno(meses, filas);
    }

    // D63(8), D63(9): en un mes sin celda, desde el en curso, el ciclo más temprano que aún no llega, el mismo que
    // generará GeneradorDeCargos; sin él, el mes queda sin mensualidad.
    private static Fila conVencimientos(ClienteDelCuaderno cliente, Fila fila, List<YearMonth> meses,
            Optional<LocalDate> cuentaDesde, LocalDate hoy) {
        if (cuentaDesde.isEmpty()) {
            return fila;
        }
        Map<Long, Set<LocalDate>> conCargo = fechasConCargo(cliente);
        Map<YearMonth, LocalDate> vencen = new TreeMap<>();
        meses.stream().filter(mes -> !mes.isBefore(YearMonth.from(hoy)) && fila.celda(mes).isEmpty())
                .forEach(mes -> cliente.motos().stream()
                        .flatMap(m -> ciclosSinCargo(m, mes, cuentaDesde.get(), hoy,
                                conCargo.getOrDefault(m.idMoto(), Set.of())).stream())
                        .min(Comparator.naturalOrder())
                        .ifPresent(ciclo -> vencen.put(mes, ciclo)));
        return new Fila(fila.idCliente(), fila.alias(), fila.baja(), fila.diasDePago(), fila.saldo(),
                fila.diasDeAtraso(), fila.atraso(), fila.celdas(), vencen);
    }

    // RN-15, D62(3), D63(11): sale quien tiene, en una moto activa, un plan mensual que rige hoy o empieza después, y
    // cualquiera con saldo distinto de cero: quien pasó a por días o se dio de baja, mientras deba o tenga a favor.
    private static Optional<Fila> filaSiVa(ClienteDelCuaderno cliente, SeriePrecios mensualidad,
            Optional<LocalDate> cuentaDesde, LocalDate hoy, int umbral) {
        Fila fila = fila(cliente, mensualidad, cuentaDesde, hoy, umbral);
        boolean pagaMensualidad = cliente.motos().stream()
                .filter(m -> m.baja() == null || m.baja().isAfter(hoy))
                .anyMatch(m -> mensualHoyODespues(m, hoy));
        return pagaMensualidad || fila.saldo().signum() != 0 ? Optional.of(fila) : Optional.empty();
    }

    private static boolean mensualHoyODespues(MotoACobrar moto, LocalDate hoy) {
        boolean rigeHoy = moto.planes().stream().filter(p -> !p.desde().isAfter(hoy))
                .max(Comparator.comparing(PlanDeMoto::desde)).filter(PlanDeMoto::mensual).isPresent();
        return rigeHoy || moto.planes().stream().anyMatch(p -> p.mensual() && p.desde().isAfter(hoy));
    }

    // Sin fecha de inicio no hay cuenta (D58(8)); después del mes en curso, hasta el último ADELANTADO (D62(7)).
    private static List<YearMonth> meses(List<Fila> filas, Optional<LocalDate> cuentaDesde, LocalDate hoy) {
        if (cuentaDesde.isEmpty()) {
            return List.of();
        }
        YearMonth actual = YearMonth.from(hoy);
        YearMonth desde = Stream.of(actual.minusMonths(MESES_ATRAS), YearMonth.from(cuentaDesde.get()))
                .max(Comparator.naturalOrder()).orElseThrow();
        YearMonth hasta = filas.stream().flatMap(f -> f.celdas().entrySet().stream())
                .filter(e -> e.getValue().estado() == EstadoDelMes.ADELANTADO).map(Map.Entry::getKey)
                .max(Comparator.naturalOrder()).filter(m -> m.isAfter(actual)).orElse(actual);
        return Stream.iterate(desde, m -> !m.isAfter(hasta), m -> m.plusMonths(1)).toList();
    }

    private static Fila fila(ClienteDelCuaderno cliente, SeriePrecios mensualidad, Optional<LocalDate> cuentaDesde,
            LocalDate hoy, int umbral) {
        EstadoDeCuenta cuenta = EstadoDeCuenta.de(cliente.cargos(), cliente.pagos(), hoy);
        Map<YearMonth, Celda> celdas = new TreeMap<>();
        cuenta.cargos().stream()
                .collect(Collectors.groupingBy(c -> YearMonth.from(c.cargo().fecha())))
                .forEach((mes, delMes) -> celdas.put(mes, celda(delMes, umbral)));
        if (cuenta.saldo().signum() < 0 && cuentaDesde.isPresent()) {
            adelantados(cliente, cuenta.saldo().negate(), mensualidad, cuentaDesde.get(), hoy)
                    .forEach(mes -> celdas.put(mes, new Celda(EstadoDelMes.ADELANTADO, BigDecimal.ZERO, 0, null)));
        }
        Optional<Long> dias = cuenta.cargos().stream().filter(c -> c.estado() != EstadoDelMes.PAGADO)
                .map(EstadoDeCuenta.CargoCubierto::diasDeAtraso).max(Comparator.naturalOrder());
        return new Fila(cliente.idCliente(), cliente.alias(), cliente.baja(), diasDePago(cliente, hoy), cuenta.saldo(),
                dias.orElse(0L), dias.map(d -> Atraso.de(d, umbral)).orElse(null), celdas, Map.of());
    }

    // D62(1): PAGADO si todas las mensualidades del mes están cubiertas, DEBE si ninguna tiene nada cubierto y
    // PARCIAL en otro caso. Los días son los de la más antigua sin cubrir (CD-17, CD-24).
    private static Celda celda(List<EstadoDeCuenta.CargoCubierto> delMes, int umbral) {
        List<EstadoDeCuenta.CargoCubierto> sinCubrir = delMes.stream()
                .filter(c -> c.estado() != EstadoDelMes.PAGADO).toList();
        if (sinCubrir.isEmpty()) {
            return new Celda(EstadoDelMes.PAGADO, BigDecimal.ZERO, 0, null);
        }
        EstadoDelMes estado = delMes.stream().allMatch(c -> c.estado() == EstadoDelMes.DEBE)
                ? EstadoDelMes.DEBE : EstadoDelMes.PARCIAL;
        BigDecimal falta = sinCubrir.stream().map(EstadoDeCuenta.CargoCubierto::falta)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long dias = sinCubrir.stream().mapToLong(EstadoDeCuenta.CargoCubierto::diasDeAtraso).max().orElse(0);
        return new Celda(estado, falta, dias, Atraso.de(dias, umbral));
    }

    // RN-07, D62(2), CD-14: lo que sobra cubre mes a mes los ciclos posteriores a hoy que aún no tienen cargo, con el
    // precio que regirá ese día (RN-09). Un mes sale ADELANTADO solo si alcanza para todos sus ciclos; lo que no
    // alcanza sigue a favor. Un mes que ya tiene cargos no cambia de estado, pero también consume lo que sobra.
    private static List<YearMonth> adelantados(ClienteDelCuaderno cliente, BigDecimal sobra, SeriePrecios mensualidad,
            LocalDate cuentaDesde, LocalDate hoy) {
        Map<Long, Set<LocalDate>> fechasConCargo = fechasConCargo(cliente);
        Set<YearMonth> conCargo = cliente.cargos().stream().filter(c -> !c.anulado())
                .map(c -> YearMonth.from(c.fecha())).collect(Collectors.toSet());
        List<YearMonth> adelantados = new ArrayList<>();
        YearMonth actual = YearMonth.from(hoy);
        for (YearMonth mes = actual; ; mes = mes.plusMonths(1)) {
            YearMonth esteMes = mes;
            List<BigDecimal> ciclos = cliente.motos().stream()
                    .flatMap(m -> ciclosSinCargo(m, esteMes, cuentaDesde, hoy,
                            fechasConCargo.getOrDefault(m.idMoto(), Set.of())).stream())
                    .map(ciclo -> mensualidad.vigenteEn(ciclo).map(Precio::valor))
                    .flatMap(Optional::stream)
                    .toList();
            if (ciclos.isEmpty()) {
                if (mes.equals(actual)) {
                    continue;
                }
                return adelantados;
            }
            BigDecimal cuesta = ciclos.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            if (cuesta.compareTo(sobra) > 0) {
                return adelantados;
            }
            sobra = sobra.subtract(cuesta);
            if (!conCargo.contains(mes)) {
                adelantados.add(mes);
            }
        }
    }

    private static Map<Long, Set<LocalDate>> fechasConCargo(ClienteDelCuaderno cliente) {
        return cliente.cargos().stream()
                .collect(Collectors.groupingBy(Cargo::idMoto, Collectors.mapping(Cargo::fecha, Collectors.toSet())));
    }

    // Los mismos ciclos que generará GeneradorDeCargos: del plan mensual que rige ese día, desde la fecha de inicio y
    // hasta la baja (RF-03, RF-04, RN-17). Una fecha con cargo, aunque esté anulado, no se vuelve a cobrar (D58(1)).
    private static List<LocalDate> ciclosSinCargo(MotoACobrar moto, YearMonth mes, LocalDate cuentaDesde,
            LocalDate hoy, Set<LocalDate> fechasConCargo) {
        List<PlanDeMoto> planes = moto.planes().stream().sorted(Comparator.comparing(PlanDeMoto::desde)).toList();
        List<LocalDate> ciclos = new ArrayList<>();
        for (int i = 0; i < planes.size(); i++) {
            PlanDeMoto plan = planes.get(i);
            LocalDate ciclo = GeneradorDeCargos.cicloEn(plan.desde(), mes);
            LocalDate hastaAntesDe = i + 1 < planes.size() ? planes.get(i + 1).desde() : null;
            if (plan.mensual() && !ciclo.isBefore(plan.desde()) && ciclo.isAfter(hoy)
                    && !ciclo.isBefore(cuentaDesde) && (hastaAntesDe == null || ciclo.isBefore(hastaAntesDe))
                    && (moto.baja() == null || !ciclo.isAfter(moto.baja())) && !fechasConCargo.contains(ciclo)) {
                ciclos.add(ciclo);
            }
        }
        return ciclos;
    }

    // D62(4), D62(8): el día de pago de cada moto es el del plan mensual que rige hoy (o el día de la baja), o el del
    // primero si aún no rige ninguno. Las motos de baja no cuentan, salvo que el cliente entero esté de baja.
    private static List<Integer> diasDePago(ClienteDelCuaderno cliente, LocalDate hoy) {
        LocalDate referencia = cliente.baja() != null && cliente.baja().isBefore(hoy) ? cliente.baja() : hoy;
        return cliente.motos().stream()
                .filter(m -> cliente.baja() != null || m.baja() == null)
                .map(m -> planQueRige(m, referencia))
                .flatMap(Optional::stream)
                .filter(PlanDeMoto::mensual)
                .map(p -> p.desde().getDayOfMonth())
                .distinct().sorted().toList();
    }

    private static Optional<PlanDeMoto> planQueRige(MotoACobrar moto, LocalDate dia) {
        List<PlanDeMoto> planes = moto.planes().stream().sorted(Comparator.comparing(PlanDeMoto::desde)).toList();
        return planes.stream().filter(p -> !p.desde().isAfter(dia)).reduce((anterior, siguiente) -> siguiente)
                .or(() -> planes.stream().findFirst());
    }
}

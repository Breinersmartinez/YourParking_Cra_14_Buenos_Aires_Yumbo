package com.example.parking_management.cuenta.dominio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// RF-05, RN-02, RN-14: calcula los cargos mensuales que faltan de una moto hasta hoy (America/Bogota), sin depender
// de que el servidor haya corrido cada día (CD-22). El ciclo sigue anclado al día de pago del plan, con tope en
// el último día del mes (RN-17, CD-11, CD-25, CD-26). No guarda nada ni cobra por días (I7).
public final class GeneradorDeCargos {

    private final Clock reloj;

    public GeneradorDeCargos(Clock reloj) {
        this.reloj = reloj;
    }

    // D58(8): sin fecha de inicio no se genera ningún cargo (CD-29). Un ciclo sin mensualidad vigente ese día se
    // salta y se genera cuando se ponga el precio (D53(4)). fechasConCargo incluye los anulados: uno anulado no
    // se regenera (D58(1)).
    public List<CargoNuevo> faltantes(Optional<LocalDate> cuentaDesde, MotoACobrar moto, SeriePrecios mensualidad,
            Set<LocalDate> fechasConCargo) {
        if (cuentaDesde.isEmpty()) {
            return List.of();
        }
        LocalDate hoy = LocalDate.now(reloj);
        LocalDate ultimo = moto.baja() != null && moto.baja().isBefore(hoy) ? moto.baja() : hoy;
        List<PlanDeMoto> planes = moto.planes().stream().sorted(Comparator.comparing(PlanDeMoto::desde)).toList();

        List<CargoNuevo> faltantes = new ArrayList<>();
        for (int i = 0; i < planes.size(); i++) {
            PlanDeMoto plan = planes.get(i);
            if (!plan.mensual()) {
                continue;
            }
            // RF-03: un plan cobra hasta antes de que empiece el siguiente.
            LocalDate hastaAntesDe = i + 1 < planes.size() ? planes.get(i + 1).desde() : null;
            for (LocalDate ciclo : ciclosDesde(plan.desde(), ultimo)) {
                if (hastaAntesDe != null && !ciclo.isBefore(hastaAntesDe)) {
                    break;
                }
                if (ciclo.isBefore(cuentaDesde.get()) || fechasConCargo.contains(ciclo)) {
                    continue;
                }
                mensualidad.vigenteEn(ciclo)
                        .ifPresent(precio -> faltantes.add(new CargoNuevo(moto.idMoto(), ciclo, precio.valor())));
            }
        }
        return faltantes;
    }

    // El primer ciclo es el día de DESDE; los siguientes vuelven al mismo día de cada mes, o al último si el mes
    // es más corto: 31-ene, 28-feb, 31-mar (CD-11), no 31-ene, 28-feb, 28-mar.
    static List<LocalDate> ciclosDesde(LocalDate desde, LocalDate hasta) {
        List<LocalDate> ciclos = new ArrayList<>();
        YearMonth mes = YearMonth.from(desde);
        LocalDate ciclo = desde;
        while (!ciclo.isAfter(hasta)) {
            ciclos.add(ciclo);
            mes = mes.plusMonths(1);
            ciclo = cicloEn(desde, mes);
        }
        return ciclos;
    }

    // El ciclo de ese mes para un plan que empezó en DESDE; el cuaderno lo usa para proyectar los meses adelantados.
    static LocalDate cicloEn(LocalDate desde, YearMonth mes) {
        return mes.atDay(Math.min(desde.getDayOfMonth(), mes.lengthOfMonth()));
    }
}

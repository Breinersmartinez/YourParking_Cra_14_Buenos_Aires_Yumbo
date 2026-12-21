package com.example.parking_management.cuenta;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

// Reloj de prueba en America/Bogota que se puede adelantar sin esperar (CS-10); la fecha del equipo nunca cuenta.
public class RelojAdelantable extends Clock {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private Instant instante;

    public RelojAdelantable(String fechaHoraDeBogota) {
        this.instante = LocalDateTime.parse(fechaHoraDeBogota).atZone(BOGOTA).toInstant();
    }

    public void fijar(String fechaHoraDeBogota) {
        this.instante = LocalDateTime.parse(fechaHoraDeBogota).atZone(BOGOTA).toInstant();
    }

    public void adelantar(Duration lapso) {
        instante = instante.plus(lapso);
    }

    @Override
    public ZoneId getZone() {
        return BOGOTA;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        throw new UnsupportedOperationException("El reloj de prueba solo marca la hora de Bogotá");
    }

    @Override
    public Instant instant() {
        return instante;
    }
}

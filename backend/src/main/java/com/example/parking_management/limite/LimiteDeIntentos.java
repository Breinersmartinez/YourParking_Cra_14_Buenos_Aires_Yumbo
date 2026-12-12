package com.example.parking_management.limite;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

// Cuenta los inicios de sesión fallidos por IP en una ventana de 1 minuto que empieza con el primer fallo (RNF-13, D22).
// Con la ventana llena, la IP espera aunque traiga la clave correcta (CS-01). Vive en memoria: un reinicio del dyno
// la vacía, y el tope de IP cuida los 0,5 GB del dyno. No limita nada fuera del login (RNF-18).
public class LimiteDeIntentos {

    static final Duration VENTANA = Duration.ofMinutes(1);

    private final int maximoFallos;
    private final int topeDeIps;
    private final Clock clock;
    private final Map<String, Ventana> ventanas = new LinkedHashMap<>();

    private static final class Ventana {
        private final Instant inicio;
        private int fallos = 1;

        private Ventana(Instant inicio) {
            this.inicio = inicio;
        }
    }

    public LimiteDeIntentos(int maximoFallos, int topeDeIps, Clock clock) {
        this.maximoFallos = maximoFallos;
        this.topeDeIps = topeDeIps;
        this.clock = clock;
    }

    // Lo que le falta a la IP para volver a intentar, o vacío si puede intentar ya.
    public synchronized Optional<Duration> espera(String ip) {
        Instant ahora = clock.instant();
        Ventana ventana = ventanas.get(ip);
        if (ventana == null || vencida(ventana, ahora)) {
            ventanas.remove(ip);
            return Optional.empty();
        }
        if (ventana.fallos < maximoFallos) {
            return Optional.empty();
        }
        return Optional.of(Duration.between(ahora, ventana.inicio.plus(VENTANA)));
    }

    public synchronized void registrarFallo(String ip) {
        Instant ahora = clock.instant();
        Ventana ventana = ventanas.get(ip);
        if (ventana != null && !vencida(ventana, ahora)) {
            ventana.fallos++;
            return;
        }
        ventanas.remove(ip);
        ventanas.put(ip, new Ventana(ahora));
        if (ventanas.size() > topeDeIps) {
            hacerEspacio(ahora);
        }
    }

    synchronized int ipsGuardadas() {
        return ventanas.size();
    }

    // Primero salen las ventanas vencidas; si no alcanza, la más vieja (orden de llegada).
    private void hacerEspacio(Instant ahora) {
        ventanas.values().removeIf(ventana -> vencida(ventana, ahora));
        Iterator<String> masViejas = ventanas.keySet().iterator();
        while (ventanas.size() > topeDeIps && masViejas.hasNext()) {
            masViejas.next();
            masViejas.remove();
        }
    }

    private static boolean vencida(Ventana ventana, Instant ahora) {
        return !ahora.isBefore(ventana.inicio.plus(VENTANA));
    }
}

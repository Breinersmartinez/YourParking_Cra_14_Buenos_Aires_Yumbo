package com.example.parking_management.limite;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

// RNF-13 y CS-01: 5 fallidos por minuto por IP; desde el sexto intento, espera hasta que cierre la ventana.
class LimiteDeIntentosTest {

    private static final Instant INICIO = Instant.parse("2026-12-11T15:00:00Z");

    private static final class RelojDePrueba extends Clock {
        private Instant ahora = INICIO;

        void avanzar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("America/Bogota");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }

    private final RelojDePrueba reloj = new RelojDePrueba();
    private final LimiteDeIntentos limite = new LimiteDeIntentos(5, 3, reloj);

    private void fallar(String ip, int veces) {
        for (int i = 0; i < veces; i++) {
            limite.registrarFallo(ip);
        }
    }

    @Test
    void cincoFallidosPasanYElSextoIntentoEspera() {
        fallar("203.0.113.1", 4);
        assertThat(limite.espera("203.0.113.1")).isEmpty();
        fallar("203.0.113.1", 1);
        assertThat(limite.espera("203.0.113.1")).contains(Duration.ofMinutes(1));
    }

    @Test
    void laEsperaEsLoQueFaltaParaCerrarLaVentana() {
        fallar("203.0.113.1", 5);
        reloj.avanzar(Duration.ofSeconds(20));
        assertThat(limite.espera("203.0.113.1")).contains(Duration.ofSeconds(40));
    }

    @Test
    void alCerrarLaVentanaVuelveAIntentar() {
        fallar("203.0.113.1", 5);
        reloj.avanzar(Duration.ofMinutes(1));
        assertThat(limite.espera("203.0.113.1")).isEmpty();
        fallar("203.0.113.1", 1);
        assertThat(limite.espera("203.0.113.1")).isEmpty();
    }

    @Test
    void otraIpNoSeAfecta() {
        fallar("203.0.113.1", 5);
        assertThat(limite.espera("203.0.113.2")).isEmpty();
    }

    @Test
    void conElTopeLlenoSaleLaIpMasVieja() {
        fallar("203.0.113.1", 5);
        reloj.avanzar(Duration.ofSeconds(1));
        fallar("203.0.113.2", 5);
        fallar("203.0.113.3", 5);
        fallar("203.0.113.4", 1);
        assertThat(limite.ipsGuardadas()).isEqualTo(3);
        assertThat(limite.espera("203.0.113.1")).isEmpty();
        assertThat(limite.espera("203.0.113.2")).isPresent();
    }

    @Test
    void conElTopeLlenoSalenPrimeroLasVencidas() {
        fallar("203.0.113.1", 1);
        reloj.avanzar(Duration.ofSeconds(30));
        fallar("203.0.113.2", 5);
        reloj.avanzar(Duration.ofSeconds(31));
        fallar("203.0.113.3", 5);
        fallar("203.0.113.4", 5);
        assertThat(limite.ipsGuardadas()).isEqualTo(3);
        assertThat(limite.espera("203.0.113.2")).isPresent();
    }
}

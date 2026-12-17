package com.example.parking_management.config;

import com.example.parking_management.limite.IpDelClienteFilter;
import com.example.parking_management.limite.LimiteDeIntentos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.validation.ValidationConfigurationCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.ForwardedHeaderFilter;

import java.time.Clock;
import java.time.ZoneId;

// Orden de los primeros filtros. Spring Boot registra ForwardedHeaderFilter con la máxima prioridad y no lo hace si
// ya hay uno: este registro lo reemplaza y lo pone después de IpDelClienteFilter, que tiene que leer X-Forwarded-For
// antes de que ese filtro la esconda (RNF-13, RNF-17; medido en el paso 1 de BSM-17).
@Configuration
public class FiltrosConfig {

    private static final int TOPE_DE_IPS = 10_000;

    @Bean
    public FilterRegistrationBean<IpDelClienteFilter> ipDelClienteFilter() {
        FilterRegistrationBean<IpDelClienteFilter> registro = new FilterRegistrationBean<>(new IpDelClienteFilter());
        registro.addUrlPatterns("/api/auth/login");
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }

    @Bean
    public FilterRegistrationBean<ForwardedHeaderFilter> reenvioDeCabeceras() {
        FilterRegistrationBean<ForwardedHeaderFilter> registro = new FilterRegistrationBean<>(new ForwardedHeaderFilter());
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return registro;
    }

    @Bean
    public LimiteDeIntentos limiteDeIntentos(@Value("${login.intentos-por-minuto}") int intentosPorMinuto, Clock clock) {
        return new LimiteDeIntentos(intentosPorMinuto, TOPE_DE_IPS, clock);
    }

    // Toda fecha de negocio se calcula en America/Bogota, aunque el servidor esté en UTC (AGENTS.md).
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    // @FutureOrPresent compara con este reloj y no con el del servidor: un cambio de plan rige desde hoy en Bogotá
    // (D53(12), RN-14).
    @Bean
    public ValidationConfigurationCustomizer relojDeLaValidacion(Clock clock) {
        return configuracion -> configuracion.clockProvider(() -> clock);
    }
}

package com.example.parking_management.config;

import com.example.parking_management.model.user.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "horaDeBogota")
public class JpaAuditingConfig {

    // RN-14, RF-25: FECHA_CREACION y ULTIMA_MODIFICACION_DATE toman la hora del mismo reloj de Bogotá que las reglas y
    // no la del servidor, que en Heroku está en UTC; así «registró el … a las …» coincide con la anulación (BSM-31).
    @Bean
    public DateTimeProvider horaDeBogota(Clock reloj) {
        return () -> Optional.of(LocalDateTime.now(reloj));
    }

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                Object principal = auth.getPrincipal();
                if (principal instanceof User user) {
                    if (user.getUsername() != null) {
                        return Optional.of(user.getUsername());
                    }
                    if (user.getEmail() != null) {
                        return Optional.of(user.getEmail());
                    }
                }
                if (principal instanceof String name) {
                    return Optional.of(name);
                }
            }
            return Optional.of("system");
        };
    }
}

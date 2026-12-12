package com.example.parking_management.config;

import com.example.parking_management.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final List<String> origenesPermitidos;

    // RNF-15: los orígenes salen de CORS_ORIGENES, sin valor por omisión; sin la variable, la API no arranca.
    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, @Value("${cors.origenes}") List<String> origenesPermitidos) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.origenesPermitidos = origenesPermitidos;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // RNF-17: HSTS de 1 año sin subdominios ni preload; Spring lo emite solo si la petición llegó por HTTPS,
                // que sabe por X-Forwarded-Proto (server.forward-headers-strategy=framework). nosniff va por omisión.
                .headers(headers -> headers.httpStrictTransportSecurity(hsts -> hsts
                        .maxAgeInSeconds(Duration.ofDays(365).toSeconds())
                        .includeSubDomains(false)))
                // RNF-14, D21: sin cookies de sesión no hay CSRF; la API se autentica solo con Authorization: Bearer.
                // Si el token pasara a una cookie, se activa CSRF antes de ese cambio.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Registrar pide sesión aquí, antes de validar el cuerpo, para que sin token responda 401;
                        // el permiso del módulo usuarios lo revisa AuthController (D44(7)). Va antes del permitAll
                        // de /api/auth/** porque gana la primera regla que coincide.
                        .requestMatchers("/api/auth/register").authenticated()
                        .requestMatchers("/api/auth/**").permitAll()

                        // Swagger queda público; con el perfil prod está apagado y estas rutas dan 404 (RNF-19).
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()

                        // health es público: lo revisan el compose, run.sh y el despliegue (D45(3)).
                        .requestMatchers("/actuator/health/**").permitAll()

                        // Los errores (404, 400) se despachan a /error; si no fuera pública, todo error saldría 401.
                        .requestMatchers("/error").permitAll()

                        // RF-37, CS-11: la Configuración del negocio se lee sin token, y solo con GET. Editarla va por
                        // /api/negocio, que cae en anyRequest: pide sesión antes de validar el cuerpo y responde 401.
                        .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // RF-32: sin token válido, 401; Spring Security respondería 403 por omisión.
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // RNF-15: métodos y cabeceras explícitos y sin credenciales, porque el token va en Authorization y no en una cookie.
    // Retry-After se expone para que el login muestre la espera del 429 (RNF-13). Las vistas previas de Vercel no
    // entran: tendrían claves reales con código sin revisar (D48(3)).
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origenesPermitidos);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setExposedHeaders(List.of("Retry-After"));
        configuration.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

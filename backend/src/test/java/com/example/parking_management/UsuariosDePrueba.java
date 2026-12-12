package com.example.parking_management;

import com.example.parking_management.jwt.JwtService;
import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.IdentificationType;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

// Crea usuarios ficticios con identificación y correo únicos, porque la base H2 se comparte entre las pruebas.
@TestComponent
public class UsuariosDePrueba {

    public static final String CLAVE = "clave-de-prueba-1";
    private static final AtomicInteger SIGUIENTE = new AtomicInteger(900_000);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String llave;

    public UsuariosDePrueba(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                            @Value("${jwt.secret.key}") String llave) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.llave = llave;
    }

    public User crear(Role role, boolean activo) {
        int id = SIGUIENTE.incrementAndGet();
        User user = new User(id, IdentificationType.CC, "Prueba", "Ficticia", passwordEncoder.encode(CLAVE),
                "usuario" + id + "@ejemplo.test", null, null, LocalDateTime.now(), role, activo);
        return userRepository.save(user);
    }

    public String token(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    public String tokenVencido(User user) {
        long ahora = System.currentTimeMillis();
        return "Bearer " + Jwts.builder()
                .subject(user.getEmail())
                .issuedAt(new Date(ahora - 7_200_000))
                .expiration(new Date(ahora - 3_600_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(llave)))
                .compact();
    }

    public String tokenDeOtraLlave(User user) {
        return "Bearer " + Jwts.builder()
                .subject(user.getEmail())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(Jwts.SIG.HS256.key().build())
                .compact();
    }
}

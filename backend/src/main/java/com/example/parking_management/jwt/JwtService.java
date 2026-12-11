package com.example.parking_management.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret.key}")
    private String secretKey;

    // D48(2): 12 horas por omisión, un día de cobro; el token vive en localStorage (R15).
    @Value("${jwt.vencimiento.horas}")
    private long vencimientoHoras;

    public String generateToken(UserDetails userDetails) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + Duration.ofHours(vencimientoHoras).toMillis()))
                .signWith(getSignInKey())
                .compact();
    }

    // Lanza JwtException si el token está vencido, mal firmado o mal formado.
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // RF-32: un usuario desactivado pierde el acceso aunque su token siga vigente.
    public boolean isTokenValid(String username, UserDetails userDetails) {
        return userDetails.isEnabled() && username.equals(userDetails.getUsername());
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }
}

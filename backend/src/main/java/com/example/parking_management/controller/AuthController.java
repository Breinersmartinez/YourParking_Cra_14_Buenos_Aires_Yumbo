package com.example.parking_management.controller;

import com.example.parking_management.dto.authDTO.AuthResponse;
import com.example.parking_management.dto.authDTO.LoginRequest;
import com.example.parking_management.dto.userDTO.RegisterRequest;
import com.example.parking_management.exception.DemasiadosIntentosException;
import com.example.parking_management.limite.IpDelClienteFilter;
import com.example.parking_management.limite.LimiteDeIntentos;
import com.example.parking_management.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/auth")

public class AuthController {

    private final AuthService authService;
    private final LimiteDeIntentos limiteDeIntentos;

    public AuthController(AuthService authService, LimiteDeIntentos limiteDeIntentos) {
        this.authService = authService;
        this.limiteDeIntentos = limiteDeIntentos;
    }

    // D44(7): crear usuarios pide el permiso del módulo usuarios. Sin sesión, la ruta responde 401.
    @PostMapping("/register")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'CREAR')")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    // RNF-13: el límite se decide aquí, después del CORS, para que el navegador pueda leer el 429 y su Retry-After.
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String ip = (String) http.getAttribute(IpDelClienteFilter.ATRIBUTO);
        limiteDeIntentos.espera(ip).ifPresent(espera -> {
            throw new DemasiadosIntentosException(espera);
        });
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (AuthenticationException e) {
            limiteDeIntentos.registrarFallo(ip);
            throw e;
        }
    }
}

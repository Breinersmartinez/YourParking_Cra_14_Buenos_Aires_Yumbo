package com.example.parking_management.controller;

import com.example.parking_management.dto.negocioDTO.NegocioRequest;
import com.example.parking_management.dto.negocioDTO.NegocioResponse;
import com.example.parking_management.service.NegocioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// RF-37: la página pública lee los datos del negocio sin token y solo el ADMIN los cambia (CS-11).
@RestController
public class NegocioController {

    private final NegocioService negocioService;

    public NegocioController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping("/api/public/negocio")
    public ResponseEntity<NegocioResponse> leer() {
        return ResponseEntity.ok(negocioService.leer());
    }

    @PutMapping("/api/negocio")
    @PreAuthorize("@permisos.puede(authentication, 'CONFIGURACION', 'ACTUALIZAR')")
    public ResponseEntity<NegocioResponse> actualizar(@Valid @RequestBody NegocioRequest request) {
        return ResponseEntity.ok(negocioService.actualizar(request));
    }
}

package com.example.parking_management.controller;

import com.example.parking_management.dto.receptorDTO.ReceptorRequest;
import com.example.parking_management.dto.receptorDTO.ReceptorResponse;
import com.example.parking_management.service.ReceptorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// RF-27 con los permisos de D58(9): el OPERATOR lee la lista para el pago; agregar, renombrar y desactivar son del ADMIN.
@RestController
@RequestMapping("/api/receptores")
public class ReceptorController {

    private final ReceptorService receptorService;

    public ReceptorController(ReceptorService receptorService) {
        this.receptorService = receptorService;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'RECEPTORES', 'VER')")
    public ResponseEntity<List<ReceptorResponse>> listar() {
        return ResponseEntity.ok(receptorService.listar());
    }

    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'RECEPTORES', 'CREAR')")
    public ResponseEntity<ReceptorResponse> agregar(@Valid @RequestBody ReceptorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receptorService.agregar(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'RECEPTORES', 'ACTUALIZAR')")
    public ResponseEntity<ReceptorResponse> renombrar(@PathVariable Long id, @Valid @RequestBody ReceptorRequest request) {
        return ResponseEntity.ok(receptorService.renombrar(id, request));
    }

    @PostMapping("/{id}/desactivacion")
    @PreAuthorize("@permisos.puede(authentication, 'RECEPTORES', 'ELIMINAR')")
    public ResponseEntity<ReceptorResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(receptorService.ponerActivo(id, false));
    }

    @PostMapping("/{id}/activacion")
    @PreAuthorize("@permisos.puede(authentication, 'RECEPTORES', 'ACTUALIZAR')")
    public ResponseEntity<ReceptorResponse> activar(@PathVariable Long id) {
        return ResponseEntity.ok(receptorService.ponerActivo(id, true));
    }
}

package com.example.parking_management.controller;

import com.example.parking_management.dto.canalDTO.CanalRequest;
import com.example.parking_management.dto.canalDTO.CanalResponse;
import com.example.parking_management.service.CanalTransferenciaService;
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

// RF-28 con los permisos de D58(9): el OPERATOR lee los canales para el pago; agregar, renombrar y desactivar son
// del ADMIN. Un canal nuevo se agrega sin programar.
@RestController
@RequestMapping("/api/canales")
public class CanalTransferenciaController {

    private final CanalTransferenciaService canalService;

    public CanalTransferenciaController(CanalTransferenciaService canalService) {
        this.canalService = canalService;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'METODOS_PAGO', 'VER')")
    public ResponseEntity<List<CanalResponse>> listar() {
        return ResponseEntity.ok(canalService.listar());
    }

    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'METODOS_PAGO', 'CREAR')")
    public ResponseEntity<CanalResponse> agregar(@Valid @RequestBody CanalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(canalService.agregar(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'METODOS_PAGO', 'ACTUALIZAR')")
    public ResponseEntity<CanalResponse> renombrar(@PathVariable Long id, @Valid @RequestBody CanalRequest request) {
        return ResponseEntity.ok(canalService.renombrar(id, request));
    }

    @PostMapping("/{id}/desactivacion")
    @PreAuthorize("@permisos.puede(authentication, 'METODOS_PAGO', 'ELIMINAR')")
    public ResponseEntity<CanalResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(canalService.ponerActivo(id, false));
    }

    @PostMapping("/{id}/activacion")
    @PreAuthorize("@permisos.puede(authentication, 'METODOS_PAGO', 'ACTUALIZAR')")
    public ResponseEntity<CanalResponse> activar(@PathVariable Long id) {
        return ResponseEntity.ok(canalService.ponerActivo(id, true));
    }
}

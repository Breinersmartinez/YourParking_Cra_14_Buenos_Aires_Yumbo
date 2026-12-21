package com.example.parking_management.controller;

import com.example.parking_management.dto.motoDTO.CambioDePlanRequest;
import com.example.parking_management.dto.motoDTO.MotoNuevaRequest;
import com.example.parking_management.dto.motoDTO.MotoRequest;
import com.example.parking_management.dto.motoDTO.MotoResponse;
import com.example.parking_management.dto.motoDTO.PlanRequest;
import com.example.parking_management.service.MotoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// RF-02 y el plan de cada moto, con los permisos de D53(2) y D54(1): el OPERATOR agrega y edita motos; cambiar,
// corregir o anular el plan y dar de baja son del ADMIN.
@RestController
public class MotoController {

    private final MotoService motoService;

    public MotoController(MotoService motoService) {
        this.motoService = motoService;
    }

    @PostMapping("/api/clientes/{idCliente}/motos")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'CREAR')")
    public ResponseEntity<MotoResponse> agregar(@PathVariable Long idCliente,
                                                @Valid @RequestBody MotoNuevaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(motoService.agregar(idCliente, request));
    }

    @PutMapping("/api/motos/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'ACTUALIZAR')")
    public ResponseEntity<MotoResponse> actualizar(@PathVariable Long id, @Valid @RequestBody MotoRequest request) {
        return ResponseEntity.ok(motoService.actualizar(id, request));
    }

    @PostMapping("/api/motos/{id}/planes")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ACTUALIZAR')")
    public ResponseEntity<MotoResponse> cambiarPlan(@PathVariable Long id,
                                                    @Valid @RequestBody CambioDePlanRequest request) {
        return ResponseEntity.ok(motoService.cambiarPlan(id, request));
    }

    @PostMapping("/api/motos/{id}/planes/{idPlan}/anulacion")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ELIMINAR')")
    public ResponseEntity<MotoResponse> anularCambio(@PathVariable Long id, @PathVariable Long idPlan) {
        return ResponseEntity.ok(motoService.anularCambio(id, idPlan));
    }

    // Corregir anula una fila y crea otra: pide los dos permisos (RN-19).
    @PostMapping("/api/motos/{id}/planes/{idPlan}/correccion")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ACTUALIZAR') and @permisos.puede(authentication, 'PLANES', 'ELIMINAR')")
    public ResponseEntity<MotoResponse> corregirPlan(@PathVariable Long id, @PathVariable Long idPlan,
                                                     @Valid @RequestBody PlanRequest request) {
        return ResponseEntity.ok(motoService.corregirPlan(id, idPlan, request));
    }

    @PostMapping("/api/motos/{id}/baja")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'ELIMINAR')")
    public ResponseEntity<MotoResponse> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(motoService.darDeBaja(id));
    }
}

package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.CambiosDePrecios;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Precios de los cinco conceptos (RF-16). Cada método revisa su permiso contra la matriz (RF-33); corregir anula y
// crea, y pide los dos permisos (RN-19).
@RestController
public class PreciosController {

    private final CambiosDePrecios cambios;

    public PreciosController(CambiosDePrecios cambios) {
        this.cambios = cambios;
    }

    @GetMapping("/api/precios")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'VER')")
    public ResponseEntity<List<PreciosDeConceptoResponse>> ver() {
        return ResponseEntity.ok(cambios.verConceptos().stream().map(PreciosDeConceptoResponse::de).toList());
    }

    @PostMapping("/api/precios")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'CREAR')")
    public ResponseEntity<PreciosDeConceptoResponse> poner(@Valid @RequestBody PrecioRequest request) {
        return ResponseEntity.ok(PreciosDeConceptoResponse.de(
                cambios.ponerEnConcepto(request.getConcepto(), request.getValor(), request.getDesde())));
    }

    @PostMapping("/api/precios/{id}/anulacion")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'ELIMINAR')")
    public ResponseEntity<PreciosDeConceptoResponse> anular(@PathVariable Long id) {
        return ResponseEntity.ok(PreciosDeConceptoResponse.de(cambios.anularDeConcepto(id)));
    }

    @PostMapping("/api/precios/{id}/correccion")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'ACTUALIZAR') and @permisos.puede(authentication, 'TARIFAS', 'ELIMINAR')")
    public ResponseEntity<PreciosDeConceptoResponse> corregir(@PathVariable Long id,
                                                              @Valid @RequestBody CorreccionDePrecioRequest request) {
        return ResponseEntity.ok(PreciosDeConceptoResponse.de(cambios.corregirDeConcepto(id, request.getValor())));
    }
}

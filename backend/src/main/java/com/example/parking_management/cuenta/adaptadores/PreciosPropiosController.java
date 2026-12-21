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

// Precio propio de una moto (RF-17, D57(4)): mismas rutas que los precios, bajo la moto, con el módulo PLANES (D53(2)).
// Corregir anula y crea, y pide los dos permisos (RN-19).
@RestController
public class PreciosPropiosController {

    private final CambiosDePrecios cambios;

    public PreciosPropiosController(CambiosDePrecios cambios) {
        this.cambios = cambios;
    }

    @GetMapping("/api/motos/{id}/precios")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'VER')")
    public ResponseEntity<PreciosPropiosResponse> ver(@PathVariable Long id) {
        return ResponseEntity.ok(PreciosPropiosResponse.de(cambios.verDeMoto(id)));
    }

    @PostMapping("/api/motos/{id}/precios")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'CREAR')")
    public ResponseEntity<PreciosPropiosResponse> poner(@PathVariable Long id,
                                                        @Valid @RequestBody PrecioPropioRequest request) {
        return ResponseEntity.ok(PreciosPropiosResponse.de(
                cambios.ponerEnMoto(id, request.getValor(), request.getDesde())));
    }

    @PostMapping("/api/motos/{id}/precios/{idPrecio}/anulacion")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ELIMINAR')")
    public ResponseEntity<PreciosPropiosResponse> anular(@PathVariable Long id, @PathVariable Long idPrecio) {
        return ResponseEntity.ok(PreciosPropiosResponse.de(cambios.anularDeMoto(id, idPrecio)));
    }

    @PostMapping("/api/motos/{id}/precios/{idPrecio}/correccion")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ACTUALIZAR') and @permisos.puede(authentication, 'PLANES', 'ELIMINAR')")
    public ResponseEntity<PreciosPropiosResponse> corregir(@PathVariable Long id, @PathVariable Long idPrecio,
                                                           @Valid @RequestBody CorreccionDePrecioRequest request) {
        return ResponseEntity.ok(PreciosPropiosResponse.de(cambios.corregirDeMoto(id, idPrecio, request.getValor())));
    }
}

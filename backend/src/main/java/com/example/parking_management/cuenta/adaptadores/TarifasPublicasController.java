package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.CambiosDePrecios;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

// RF-35, D25: la landing lee los precios de hoy sin token, de la misma fuente que la pantalla de Tarifas. Solo los
// conceptos con precio hoy y nunca un precio propio (CS-09). Un cambio tarda hasta 60 s en verse por la caché.
@RestController
public class TarifasPublicasController {

    private final CambiosDePrecios cambios;

    public TarifasPublicasController(CambiosDePrecios cambios) {
        this.cambios = cambios;
    }

    @GetMapping("/api/public/tarifas")
    public ResponseEntity<List<TarifaPublicaResponse>> leer() {
        List<TarifaPublicaResponse> tarifas = cambios.verConceptos().stream()
                .filter(c -> c.serie().vigente().isPresent())
                .map(c -> new TarifaPublicaResponse(c.concepto(), c.serie().vigente().get().valor()))
                .toList();
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic()).body(tarifas);
    }
}

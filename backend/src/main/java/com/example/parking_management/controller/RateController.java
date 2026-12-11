package com.example.parking_management.controller;

import com.example.parking_management.dto.rateDTO.RateRequest;
import com.example.parking_management.dto.rateDTO.RateResponse;
import com.example.parking_management.service.RateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rates")
@CrossOrigin(origins = "*")
public class RateController {

    private final RateService rateService;

    public RateController(RateService rateService) {
        this.rateService = rateService;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'VER')")
    public ResponseEntity<List<RateResponse>> getAllRates() {
        return ResponseEntity.ok(rateService.getAllRates());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'VER')")
    public ResponseEntity<RateResponse> getRateById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(rateService.getRateById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/calculate")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'VER')")
    public ResponseEntity<BigDecimal> calculateCost(
            @RequestParam String tipoVehiculo,
            @RequestParam LocalDateTime entry,
            @RequestParam LocalDateTime exit) {
        try {
            return ResponseEntity.ok(rateService.calculateCost(tipoVehiculo, entry, exit));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'CREAR')")
    public ResponseEntity<RateResponse> createRate(@Valid @RequestBody RateRequest request) {
        try {
            return ResponseEntity.ok(rateService.createRate(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'TARIFAS', 'ACTUALIZAR')")
    public ResponseEntity<RateResponse> updateRate(@PathVariable Long id, @Valid @RequestBody RateRequest request) {
        try {
            return ResponseEntity.ok(rateService.updateRate(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

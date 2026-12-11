package com.example.parking_management.controller;


import com.example.parking_management.dto.vehicleDTO.VehicleRequest;
import com.example.parking_management.dto.vehicleDTO.VehicleResponse;
import com.example.parking_management.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {


    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }


    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'VER')")
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        try {
            List<VehicleResponse> Vehilces = vehicleService.getAllVehicles();
            return ResponseEntity.ok(Vehilces);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Devuelve el DTO y no la entidad: la entidad arrastra al propietario con el hash de su clave (RNF-06).
    @GetMapping("/{plate}")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'VER')")
    public ResponseEntity<VehicleResponse> getById(@PathVariable("plate") String plate) {
        return vehicleService.getVehicle(plate)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/owner/{idCard}")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'VER')")
    public ResponseEntity<List<VehicleResponse>> getByOwner(@PathVariable("idCard") Integer idCard) {
        try {
            return ResponseEntity.ok(vehicleService.getVehiclesByOwner(idCard));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'CREAR')")
    public ResponseEntity<VehicleResponse> getAll(@Valid @RequestBody VehicleRequest request) {


        try {
            return ResponseEntity.ok(vehicleService.saveOrUpdate(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }


    }

    @PutMapping("/{plate}")
    @PreAuthorize("@permisos.puede(authentication, 'MOTOS', 'ACTUALIZAR')")
    public ResponseEntity<VehicleResponse> update(@PathVariable("plate") String plate,
                                                  @Valid @RequestBody VehicleRequest request) {
        try {
            return ResponseEntity.ok(vehicleService.update(plate, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

package com.example.parking_management.controller;

import com.example.parking_management.dto.clienteDTO.AltaClienteRequest;
import com.example.parking_management.dto.clienteDTO.ClienteRequest;
import com.example.parking_management.dto.clienteDTO.ClienteResponse;
import com.example.parking_management.service.ClienteService;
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

// RF-01 y RF-04, con los permisos de D53(2): el OPERATOR ve, crea y edita; la baja es del ADMIN.
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'CLIENTES', 'VER')")
    public ResponseEntity<List<ClienteResponse>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'CLIENTES', 'VER')")
    public ResponseEntity<ClienteResponse> leer(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.leer(id));
    }

    // El alta crea el cliente y sus motos, así que pide los dos permisos; el plan inicial va con la moto y no pide
    // PLANES (D53(2)). Con el primer pago pide también crear pagos (D58(3), D58(9)).
    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'CLIENTES', 'CREAR')"
            + " and @permisos.puede(authentication, 'MOTOS', 'CREAR')"
            + " and (#request.pagoInicial == null or @permisos.puede(authentication, 'PAGOS', 'CREAR'))")
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody AltaClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'CLIENTES', 'ACTUALIZAR')")
    public ResponseEntity<ClienteResponse> actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(clienteService.actualizar(id, request));
    }

    @PostMapping("/{id}/baja")
    @PreAuthorize("@permisos.puede(authentication, 'CLIENTES', 'ELIMINAR')")
    public ResponseEntity<ClienteResponse> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.darDeBaja(id));
    }
}

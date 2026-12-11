package com.example.parking_management.controller;

import com.example.parking_management.dto.subscriptionDTO.SubscriptionRequest;
import com.example.parking_management.dto.subscriptionDTO.SubscriptionResponse;
import com.example.parking_management.model.subscription.enums.SubscriptionState;
import com.example.parking_management.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@CrossOrigin(origins = "*")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'VER')")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'VER')")
    public ResponseEntity<SubscriptionResponse> getSubscriptionById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(subscriptionService.getSubscriptionById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{idCard}")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'VER')")
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsByUser(@PathVariable Integer idCard) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByUser(idCard));
    }

    @PostMapping
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'CREAR')")
    public ResponseEntity<SubscriptionResponse> createSubscription(@Valid @RequestBody SubscriptionRequest request) {
        try {
            return ResponseEntity.ok(subscriptionService.createSubscription(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/state")
    @PreAuthorize("@permisos.puede(authentication, 'PLANES', 'ACTUALIZAR')")
    public ResponseEntity<SubscriptionResponse> updateState(@PathVariable Long id, @RequestParam SubscriptionState estado) {
        try {
            return ResponseEntity.ok(subscriptionService.updateState(id, estado));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

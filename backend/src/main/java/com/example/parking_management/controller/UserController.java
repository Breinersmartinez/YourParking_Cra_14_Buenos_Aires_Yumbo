package com.example.parking_management.controller;

import com.example.parking_management.dto.userDTO.UpdateUserRequest;
import com.example.parking_management.dto.userDTO.UserResponse;


import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.permiso.Accion;
import com.example.parking_management.permiso.Modulo;
import com.example.parking_management.permiso.Permisos;
import com.example.parking_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;
    private final Permisos permisos;

    public UserController(UserService userService, Permisos permisos) {
        this.userService = userService;
        this.permisos = permisos;
    }

    @GetMapping
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'VER')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        try {
            List<UserResponse> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{idCard}")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'VER')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Integer idCard) {
        try {
            UserResponse user = userService.getUserById(idCard);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // D48(1): cada usuario, también el OPERATOR, ve su propio perfil sin permiso del módulo usuarios.
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        try {
            String email = authentication.getName();
            UserResponse user = userService.getUserByEmail(email);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/active")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'VER')")
    public ResponseEntity<List<UserResponse>> getActiveUsers() {
        try {
            List<UserResponse> users = userService.getActiveUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'VER')")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable Role role) {
        try {
            List<UserResponse> users = userService.getUsersByRole(role);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // D48(1): sin permiso de actualizar usuarios, solo se edita el propio perfil y sin tocar rol ni estado.
    @PutMapping("/{idCard}")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'ACTUALIZAR') or #idCard == authentication.principal.idCard")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Integer idCard,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication
    ) {
        try {
            if (!permisos.puede(authentication, Modulo.USUARIOS, Accion.ACTUALIZAR)) {
                request.setRole(null);
                request.setActive(null);
            }

            UserResponse updatedUser = userService.updateUser(idCard, request);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{idCard}/deactivate")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'ELIMINAR')")
    public ResponseEntity<UserResponse> deactivateUser(@PathVariable Integer idCard) {
        try {
            UserResponse user = userService.deactivateUser(idCard);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{idCard}/activate")
    @PreAuthorize("@permisos.puede(authentication, 'USUARIOS', 'ACTUALIZAR')")
    public ResponseEntity<UserResponse> activateUser(@PathVariable Integer idCard) {
        try {
            UserResponse user = userService.activateUser(idCard);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

package com.example.parking_management.service;


import com.example.parking_management.dto.authDTO.AuthResponse;
import com.example.parking_management.dto.authDTO.LoginRequest;
import com.example.parking_management.dto.userDTO.RegisterRequest;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.jwt.JwtService;
import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictoException("El email ya está registrado");
        }
        if (userRepository.findById(request.getIdCard()).isPresent()) {
            throw new ConflictoException("La identificación ya está registrada");
        }

        User user = new User();
        user.setIdCard(request.getIdCard());
        user.setIdentificationType(request.getIdentificationType());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setDirection(request.getDirection());
        user.setRole(Role.USER);
        user.setRegistrationDate(LocalDateTime.now());
        user.setActive(true);

        userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .message("Usuario registrado exitosamente")
                .build();
    }

    // Clave mala, usuario inexistente o desactivado lanzan AuthenticationException, que la API responde con 401 (RF-32).
    public AuthResponse login(LoginRequest request) {
        User user = (User) authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        ).getPrincipal();

        String jwtToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .message("Login exitoso")
                .build();
    }
}


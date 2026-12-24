package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.model.user.User;
import com.example.parking_management.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

// La auditoría guarda a quien registró o anuló por su correo; la cuenta lo muestra por su nombre y apellido, o por el
// correo si ese usuario ya no está (D61(2)). Un usuario desactivado sigue con su nombre (RN-10). Son pocos y se leen
// enteros en cada cuenta.
@Component
class NombresDeUsuarios {

    private final UserRepository usuarios;

    NombresDeUsuarios(UserRepository usuarios) {
        this.usuarios = usuarios;
    }

    UnaryOperator<String> porCorreo() {
        Map<String, String> nombres = usuarios.findAll().stream()
                .collect(Collectors.toMap(User::getEmail, u -> u.getFirstName() + " " + u.getLastName()));
        return correo -> correo == null ? null : nombres.getOrDefault(correo, correo);
    }
}

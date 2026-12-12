package com.example.parking_management;

import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// CS-01 y CS-02 con server.forward-headers-strategy=framework, como en Heroku (RNF-13, RNF-17).
// Cada prueba usa sus propias IP, porque el límite se comparte en el contexto.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class LimiteDeIntentosEnLoginTest {

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;

    private ResultActions login(String reenviadoPor, String email, String clave) throws Exception {
        return mvc.perform(post("/api/auth/login").header("X-Forwarded-For", reenviadoPor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + clave + "\"}"));
    }

    // CS-01: del sexto en adelante, 429 con Retry-After aunque la clave sea correcta; otra IP no se afecta.
    @Test
    void elSextoIntentoDeLaMismaIpRecibe429() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        for (int i = 0; i < 5; i++) {
            login("198.51.100.10", admin.getEmail(), "clave-equivocada").andExpect(status().isUnauthorized());
        }
        login("198.51.100.10", admin.getEmail(), UsuariosDePrueba.CLAVE)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.message").exists());
        login("198.51.100.11", admin.getEmail(), UsuariosDePrueba.CLAVE).andExpect(status().isOk());
    }

    // CS-02: cambiar las entradas que manda el cliente no sirve, porque cuenta la última, la del router.
    @Test
    void cambiarLaPrimeraEntradaNoEsquivaElLimite() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        for (int i = 0; i < 5; i++) {
            login("10.0.0." + i + ", 198.51.100.20", admin.getEmail(), "clave-equivocada")
                    .andExpect(status().isUnauthorized());
        }
        login("10.0.0.99, 198.51.100.20", admin.getEmail(), UsuariosDePrueba.CLAVE)
                .andExpect(status().isTooManyRequests());
    }

    // El login correcto no cuenta como fallo.
    @Test
    void losLoginCorrectosNoSeCuentan() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        for (int i = 0; i < 6; i++) {
            login("198.51.100.30", admin.getEmail(), UsuariosDePrueba.CLAVE).andExpect(status().isOk());
        }
    }
}

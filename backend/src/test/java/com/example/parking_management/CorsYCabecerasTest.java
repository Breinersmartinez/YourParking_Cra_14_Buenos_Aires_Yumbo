package com.example.parking_management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// CS-03 (HSTS y nosniff tras el router de Heroku) y CS-04 (CORS por lista, sin credenciales). En src/test,
// CORS_ORIGENES vale http://localhost:4200.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class CorsYCabecerasTest {

    @Autowired MockMvc mvc;

    // CS-03: con X-Forwarded-Proto: https, Spring sabe que llegó por HTTPS y emite HSTS (RNF-17).
    @Test
    void porHttpsSalenHstsYNosniff() throws Exception {
        mvc.perform(get("/actuator/health").header("X-Forwarded-Proto", "https"))
                .andExpect(status().isOk())
                .andExpect(header().string("Strict-Transport-Security", "max-age=31536000"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void sinHttpsNoSaleHsts() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(header().doesNotExist("Strict-Transport-Security"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    // CS-04: un origen fuera de la lista no recibe Access-Control-Allow-Origin.
    @Test
    void origenNoListadoSinPermiso() throws Exception {
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "https://otro-sitio.ejemplo.test")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // CS-04: el origen del frontend pasa, sin credenciales, y puede leer Retry-After (RNF-13).
    @Test
    void origenDelFrontendPermitidoSinCredenciales() throws Exception {
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        mvc.perform(get("/actuator/health").header("Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Expose-Headers", "Retry-After"));
    }

    @Test
    void cabeceraNoListadaSeRechaza() throws Exception {
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "x-inventada"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}

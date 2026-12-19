package com.example.parking_management;

import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// RF-24 y D48(1) a través de los endpoints: el OPERATOR recibe 403 en lo que es del ADMIN, y el ADMIN pasa.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class PermisosPorEndpointTest {

    private static final String PRECIO = "{\"concepto\":\"DIA_CLIENTE\",\"valor\":6000,\"desde\":\"2025-03-05\"}";
    private static final String CORRECCION = "{\"valor\":7000}";

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired UserRepository userRepository;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcTemplate jdbc;

    // La base H2 se comparte entre las pruebas.
    @AfterEach
    void borrarPrecios() {
        jdbc.update("DELETE FROM parqueadero.PRECIO");
    }

    private String registro(int idCard, String rol) {
        return "{\"idCard\":" + idCard + ",\"identificationType\":\"CC\",\"firstName\":\"Luis\",\"lastName\":\"Ficticio\","
                + "\"email\":\"registro" + idCard + "@ejemplo.test\",\"password\":\"clave-larga-1\",\"role\":\"" + rol + "\"}";
    }

    private long crearPrecio(String token) throws Exception {
        String cuerpo = mvc.perform(post("/api/precios").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRECIO))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(cuerpo).get("vigente").get("id").asLong();
    }

    // RF-24: el OPERATOR no edita precios.
    @Test
    void editarPreciosEsDelAdmin() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        long id = crearPrecio(admin);

        mvc.perform(post("/api/precios/{id}/correccion", id).header("Authorization", operador)
                        .contentType(MediaType.APPLICATION_JSON).content(CORRECCION))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/precios/{id}/correccion", id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(CORRECCION))
                .andExpect(status().isOk());
        mvc.perform(get("/api/precios").header("Authorization", operador)).andExpect(status().isOk());
    }

    // D44(7): crear usuarios pide usuarios:CREAR, y se guarda el rol pedido.
    @Test
    void registrarEsDelAdminYGuardaElRolPedido() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));

        mvc.perform(post("/api/auth/register").header("Authorization", operador)
                        .contentType(MediaType.APPLICATION_JSON).content(registro(870001, "OPERATOR")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/register").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(registro(870002, "OPERATOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OPERATOR"));
        assertThat(userRepository.findById(870002).orElseThrow().getRole()).isEqualTo(Role.OPERATOR);
    }

    @Test
    void registrarConUnRolQueYaNoExisteResponde400() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        mvc.perform(post("/api/auth/register").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(registro(870003, "USER")))
                .andExpect(status().isBadRequest());
    }

    // D48(1): en usuarios, el OPERATOR solo maneja su perfil.
    @Test
    void operatorVeSuPerfilPeroNoLaListaDeUsuarios() throws Exception {
        User operador = usuarios.crear(Role.OPERATOR, true);
        String token = usuarios.token(operador);
        mvc.perform(get("/api/users/me").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/api/users").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/users/{id}", operador.getIdCard()).header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    // D48(1), D53(2): el OPERATOR ve clientes y no cambia un plan; el cuerpo es válido para que el 403 no lo tape un 400.
    @Test
    void operatorVeClientesYNoCambiaUnPlan() throws Exception {
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        mvc.perform(get("/api/clientes").header("Authorization", operador)).andExpect(status().isOk());
        mvc.perform(post("/api/motos/1/planes").header("Authorization", operador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"POR_DIAS\",\"desde\":\"2099-01-01\"}"))
                .andExpect(status().isForbidden());
    }
}

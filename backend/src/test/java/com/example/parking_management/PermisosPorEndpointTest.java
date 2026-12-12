package com.example.parking_management;

import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// RF-24 y D48(1) a través de los endpoints: el OPERATOR recibe 403 en lo que es del ADMIN, y el ADMIN pasa.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class PermisosPorEndpointTest {

    private static final String TARIFA = "{\"tipoVehiculo\":\"MOTO\",\"precioDia\":6000}";

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired UserRepository userRepository;
    @Autowired ObjectMapper objectMapper;

    private String registro(int idCard, String rol) {
        return "{\"idCard\":" + idCard + ",\"identificationType\":\"CC\",\"firstName\":\"Luis\",\"lastName\":\"Ficticio\","
                + "\"email\":\"registro" + idCard + "@ejemplo.test\",\"password\":\"clave-larga-1\",\"role\":\"" + rol + "\"}";
    }

    private long crearTarifa(String token) throws Exception {
        String cuerpo = mvc.perform(post("/api/rates").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(TARIFA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(cuerpo).get("idTarifa").asLong();
    }

    // RF-24: el OPERATOR no edita precios.
    @Test
    void editarTarifaEsDelAdmin() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        long id = crearTarifa(admin);

        mvc.perform(put("/api/rates/{id}", id).header("Authorization", operador)
                        .contentType(MediaType.APPLICATION_JSON).content(TARIFA))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/rates/{id}", id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(TARIFA))
                .andExpect(status().isOk());
        mvc.perform(get("/api/rates").header("Authorization", operador)).andExpect(status().isOk());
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

    // D48(1): el OPERATOR registra motos y solo consulta planes.
    @Test
    void operatorVeMotosYNoCambiaElEstadoDeUnPlan() throws Exception {
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        mvc.perform(get("/api/vehicles").header("Authorization", operador)).andExpect(status().isOk());
        mvc.perform(get("/api/subscriptions").header("Authorization", operador)).andExpect(status().isOk());
        mvc.perform(patch("/api/subscriptions/1/state").param("estado", "CANCELADO").header("Authorization", operador))
                .andExpect(status().isForbidden());
    }
}

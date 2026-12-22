package com.example.parking_management;

import com.example.parking_management.model.user.enums.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Quién recibe el dinero y los canales de transferencia por la API (spec 04-receptores-y-canales, 4.2 y 4.3; CA7 y
// CA8). Las dos listas siguen las mismas reglas, así que cada prueba corre sobre las dos. Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class ReceptoresYCanalesApiTest {

    private static final List<String> LISTAS = List.of("/api/receptores", "/api/canales");

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;

    private String admin;
    private String operador;

    @BeforeEach
    void entrar() {
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
    }

    // La base H2 se comparte entre las pruebas: los canales vuelven a los dos que siembra V7 (D59(1)).
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.RECEPTOR");
        jdbc.update("DELETE FROM parqueadero.CANAL_TRANSFERENCIA WHERE NOMBRE NOT IN ('Nequi', 'Bancolombia')");
        jdbc.update("UPDATE parqueadero.CANAL_TRANSFERENCIA SET ACTIVO = TRUE");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token) throws Exception {
        return mvc.perform(peticion.header("Authorization", token));
    }

    private static String nombre(String nombre) {
        return "{\"nombre\":\"" + nombre + "\"}";
    }

    private long agregar(String lista, String nombre) throws Exception {
        String respuesta = enviar(post(lista), admin, nombre(nombre)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    // CG1 y CG2: agregar sin espacios en los extremos, renombrar, desactivar y activar; repetir la desactivación o la
    // activación responde igual (D59(2), D59(3)).
    @Test
    void elAdminAgregaRenombraDesactivaYActiva() throws Exception {
        for (String lista : LISTAS) {
            String respuesta = enviar(post(lista), admin, nombre("  Marta  ")).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nombre").value("Marta"))
                    .andExpect(jsonPath("$.activo").value(true))
                    .andReturn().getResponse().getContentAsString();
            long id = json.readTree(respuesta).get("id").asLong();

            enviar(put(lista + "/{id}", id), admin, nombre("Martha")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value("Martha"));
            for (int vez = 0; vez < 2; vez++) {
                enviar(post(lista + "/{id}/desactivacion", id), admin).andExpect(status().isOk())
                        .andExpect(jsonPath("$.activo").value(false));
            }
            for (int vez = 0; vez < 2; vez++) {
                enviar(post(lista + "/{id}/activacion", id), admin).andExpect(status().isOk())
                        .andExpect(jsonPath("$.activo").value(true));
            }
        }
    }

    // D59(5): no se repite en su lista, sin distinguir mayúsculas ni tildes en mayúscula, aunque esté desactivado.
    // Renombrar a sí mismo con otra mayúscula se acepta.
    @Test
    void unNombreRepetidoDa409ConElCampo() throws Exception {
        for (String lista : LISTAS) {
            long marta = agregar(lista, "Marta");
            enviar(post(lista), admin, nombre("marta")).andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Ya está en la lista."))
                    .andExpect(jsonPath("$.campos.nombre").value("Ya está en la lista."));

            enviar(post(lista + "/{id}/desactivacion", marta), admin).andExpect(status().isOk());
            enviar(post(lista), admin, nombre("MARTA")).andExpect(status().isConflict());
            enviar(put(lista + "/{id}", marta), admin, nombre("MARTA")).andExpect(status().isOk());

            long julian = agregar(lista, "Julián");
            enviar(post(lista), admin, nombre("JULIÁN")).andExpect(status().isConflict());
            enviar(put(lista + "/{id}", julian), admin, nombre("marta")).andExpect(status().isConflict())
                    .andExpect(jsonPath("$.campos.nombre").value("Ya está en la lista."));
        }
        enviar(post("/api/canales"), admin, nombre("NEQUI")).andExpect(status().isConflict());
    }

    // RNF-16: sin nombre, con solo espacios o con 41 letras, 400 con el campo; el mensaje es el aprobado. Los espacios
    // de los extremos no cuentan para el tope de 40.
    @Test
    void unNombreVacioOLargoDa400() throws Exception {
        for (String lista : LISTAS) {
            for (String cuerpo : List.of("{}", nombre(""), nombre("   "))) {
                enviar(post(lista), admin, cuerpo).andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.campos.nombre").value("Escriba el nombre."));
            }
            enviar(post(lista), admin, nombre("x".repeat(41))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.nombre").value("El nombre va hasta 40 letras."));
            enviar(post(lista), admin, nombre("  " + "x".repeat(40) + "  ")).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nombre").value("x".repeat(40)));
        }
    }

    @Test
    void loQueNoExisteDa404() throws Exception {
        enviar(put("/api/receptores/{id}", 987654), admin, nombre("Rosa")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe esa persona."));
        enviar(post("/api/canales/{id}/desactivacion", 987654), admin).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese canal."));
    }

    // Spec 4.2: primero los activos, cada grupo por nombre.
    @Test
    void laListaVaConLosActivosPrimeroYPorNombre() throws Exception {
        agregar("/api/receptores", "Rosa");
        long marta = agregar("/api/receptores", "Marta");
        agregar("/api/receptores", "Julián");
        enviar(post("/api/receptores/{id}/desactivacion", marta), admin).andExpect(status().isOk());

        enviar(get("/api/receptores"), admin).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", contains("Julián", "Rosa", "Marta")))
                .andExpect(jsonPath("$[*].activo", contains(true, true, false)));
    }

    // CA8, RF-28: un canal nuevo se agrega sin programar y sale junto a los sembrados.
    @Test
    void unCanalNuevoSeAgregaSinProgramar() throws Exception {
        agregar("/api/canales", "Daviplata");

        enviar(get("/api/canales"), operador).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", contains("Bancolombia", "Daviplata", "Nequi")));
    }

    // D58(9): el OPERATOR lee las dos listas para el pago y no las cambia.
    @Test
    void elOperatorLeeYNoEscribe() throws Exception {
        for (String lista : LISTAS) {
            long id = agregar(lista, "Rosa");
            enviar(get(lista), operador).andExpect(status().isOk());
            enviar(post(lista), operador, nombre("Julián")).andExpect(status().isForbidden());
            enviar(put(lista + "/{id}", id), operador, nombre("Rosita")).andExpect(status().isForbidden());
            enviar(post(lista + "/{id}/desactivacion", id), operador).andExpect(status().isForbidden());
            enviar(post(lista + "/{id}/activacion", id), operador).andExpect(status().isForbidden());
        }
    }
}

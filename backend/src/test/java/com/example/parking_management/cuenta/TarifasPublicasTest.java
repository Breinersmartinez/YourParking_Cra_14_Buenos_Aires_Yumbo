package com.example.parking_management.cuenta;

import com.example.parking_management.UsuariosDePrueba;
import com.example.parking_management.model.user.enums.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tarifas públicas (spec 03-precios-tarifas, 4.3; CA10, CS-09 y CS-10). El reloj se puede adelantar: el cambio de día
// en Bogotá se prueba sin esperar. Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class TarifasPublicasTest {

    @TestConfiguration
    static class RelojDeLaPrueba {
        @Bean
        @Primary
        RelojAdelantable relojDePrueba() {
            return new RelojAdelantable("2026-12-17T12:00:00");
        }
    }

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired RelojAdelantable reloj;

    private String admin;

    @BeforeEach
    void entrar() {
        reloj.fijar("2026-12-17T12:00:00");
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.PRECIO");
        jdbc.update("DELETE FROM parqueadero.PRECIO_PROPIO");
        jdbc.update("DELETE FROM parqueadero.PLAN_MOTO");
        jdbc.update("DELETE FROM parqueadero.MOTO");
        jdbc.update("DELETE FROM parqueadero.CLIENTE");
    }

    private void poner(String concepto, String valor, String desde) throws Exception {
        mvc.perform(post("/api/precios").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"concepto\":\"" + concepto + "\",\"valor\":" + valor + ",\"desde\":\"" + desde + "\"}"))
                .andExpect(status().isOk());
    }

    // RF-35: sin token, solo concepto y valor, y solo los conceptos que ya tienen precio hoy.
    @Test
    void sinTokenSoloSalenLosConceptosConPrecioHoy() throws Exception {
        poner("MENSUALIDAD", "25000", "2026-01-01");
        poner("VISITA_NOCHE", "3000", "2026-12-17");
        poner("VISITA_DIA", "3000", "2027-01-01");

        mvc.perform(get("/api/public/tarifas"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "max-age=60, public"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].concepto").value("MENSUALIDAD"))
                .andExpect(jsonPath("$[0].valor").value(25000))
                .andExpect(jsonPath("$[0].id").doesNotExist())
                .andExpect(jsonPath("$[0].desde").doesNotExist())
                .andExpect(jsonPath("$[1].concepto").value("VISITA_NOCHE"));
    }

    // CS-09: el precio propio de una moto nunca sale.
    @Test
    void nuncaSaleElPrecioPropioDeUnaMoto() throws Exception {
        poner("DIA_CLIENTE", "6000", "2025-03-05");
        String cliente = "{\"alias\":\"Doña Remedios\",\"motos\":[{\"placa\":\"\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"POR_DIAS\",\"desde\":\"2026-11-02\"}}]}";
        String respuesta = mvc.perform(post("/api/clientes").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(cliente))
                .andReturn().getResponse().getContentAsString();
        long moto = json.readTree(respuesta).get("motos").get(0).get("id").asLong();
        mvc.perform(post("/api/motos/{id}/precios", moto).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":3000,\"desde\":\"2026-11-02\"}"))
                .andExpect(status().isOk());

        String cuerpo = mvc.perform(get("/api/public/tarifas")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(cuerpo).contains("6000").doesNotContain("3000");
    }

    // CS-09: la ruta pública no acepta escrituras.
    @Test
    void laRutaPublicaNoAceptaEscrituras() throws Exception {
        mvc.perform(post("/api/public/tarifas").contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/public/tarifas").contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/public/tarifas")).andExpect(status().isUnauthorized());
    }

    // CS-10: el valor de hoy aparece y el de mañana aparece al cambiar la fecha en Bogotá. El servidor no guarda
    // nada en caché: lo que vence a los 60 s es la copia del navegador, así que el GET siguiente ya trae lo nuevo.
    @Test
    void elPrecioDeMananaApareceAlCambiarLaFechaDeBogota() throws Exception {
        poner("MENSUALIDAD", "25000", "2026-12-17");
        poner("MENSUALIDAD", "30000", "2026-12-18");

        mvc.perform(get("/api/public/tarifas"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].valor").value(25000));

        reloj.adelantar(Duration.ofHours(11));
        mvc.perform(get("/api/public/tarifas")).andExpect(jsonPath("$[0].valor").value(25000));

        reloj.adelantar(Duration.ofHours(2));
        mvc.perform(get("/api/public/tarifas")).andExpect(jsonPath("$[0].valor").value(30000));
    }
}

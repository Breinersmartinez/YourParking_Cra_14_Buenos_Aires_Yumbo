package com.example.parking_management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// CS-08: con el perfil prod no se ven Swagger, OpenAPI ni métricas, y health no da detalles (RNF-19, D48(5)).
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class SuperficieDeProduccionTest {

    @Autowired MockMvc mvc;

    @Test
    void swaggerYOpenApiNoExisten() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().isNotFound());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound());
    }

    @Test
    void prometheusNoSeExpone() throws Exception {
        mvc.perform(get("/actuator/prometheus"))
                .andExpect(status().is(anyOf(is(401), is(404))));
    }

    @Test
    void healthSinDetalles() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"UP\"}", true));
    }
}

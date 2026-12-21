package com.example.parking_management;

import com.example.parking_management.model.user.enums.Role;
import com.fasterxml.jackson.databind.JsonNode;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Clientes, motos y planes por la API (spec 03-clientes-motos, 4.2 y 4.3; CA6 a CA8). «Hoy» es el 2026-12-14 de
// Bogotá, con un reloj fijo, para que ninguna prueba dependa del día en que corre (RN-14). Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class ClientesApiTest {

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock relojDePrueba() {
            return Clock.fixed(Instant.parse("2026-12-14T17:00:00Z"), ZoneId.of("America/Bogota"));
        }
    }

    private static final String DON_ARCADIO = """
            {"alias":"Don Arcadio","telefono":"3105550142","nota":"Paga los lunes","motos":[
              {"placa":"abc 12d","descripcion":"Boxer roja","plan":{"tipo":"MENSUAL","desde":"2026-11-03"}},
              {"placa":"","descripcion":"Pulsar blanca del hijo","plan":{"tipo":"POR_DIAS","desde":"2026-12-14"}}]}""";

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

    // La base H2 se comparte entre las pruebas y una placa no se repite entre motos activas.
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.PLAN_MOTO");
        jdbc.update("DELETE FROM parqueadero.MOTO");
        jdbc.update("DELETE FROM parqueadero.CLIENTE");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token) throws Exception {
        return mvc.perform(peticion.header("Authorization", token));
    }

    private JsonNode crear(String token, String cuerpo) throws Exception {
        String respuesta = enviar(post("/api/clientes"), token, cuerpo)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta);
    }

    private static String cliente(String alias, String placa) {
        return "{\"alias\":\"" + alias + "\",\"motos\":[{\"placa\":\"" + placa + "\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-10-20\"}}]}";
    }

    private static String plan(String tipo, String desde) {
        return "{\"tipo\":\"" + tipo + "\",\"desde\":\"" + desde + "\"}";
    }

    // CA6: un cliente con dos motos, una sin placa, y otro con las dos sin placa; la placa se guarda sin espacios y
    // en mayúsculas (RF-02).
    @Test
    void elAdminCreaClientesConMotosConYSinPlaca() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        assertThat(arcadio.at("/motos/0/placa").asText()).isEqualTo("ABC12D");
        assertThat(arcadio.at("/motos/1/placa").isNull()).isTrue();

        crear(admin, """
                {"alias":"Doña Rosa","motos":[
                  {"descripcion":"Scooter gris","plan":{"tipo":"MENSUAL","desde":"2026-12-01"}},
                  {"descripcion":"Scooter azul","plan":{"tipo":"POR_DIAS","desde":"2026-12-10"}}]}""");

        enviar(get("/api/clientes/{id}", arcadio.get("id").asLong()), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alias").value("Don Arcadio"))
                .andExpect(jsonPath("$.telefono").value("3105550142"))
                .andExpect(jsonPath("$.fechaBaja").value(nullValue()))
                .andExpect(jsonPath("$.motos", hasSize(2)))
                .andExpect(jsonPath("$.motos[0].descripcion").value("Boxer roja"))
                .andExpect(jsonPath("$.motos[0].planVigente.tipo").value("MENSUAL"))
                .andExpect(jsonPath("$.motos[0].planVigente.desde").value("2026-11-03"))
                .andExpect(jsonPath("$.motos[1].placa").value(nullValue()))
                .andExpect(jsonPath("$.motos[1].planVigente.tipo").value("POR_DIAS"));
        enviar(get("/api/clientes"), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].alias").value("Doña Rosa"))
                .andExpect(jsonPath("$[1].motos[0].placa").value(nullValue()))
                .andExpect(jsonPath("$[1].motos[1].placa").value(nullValue()));
    }

    // D53(5), D53(12), D53(14): un cambio futuro no rige todavía; anulado, el plan vigente sigue igual y su fecha
    // se vuelve a programar. La anulación guarda quién la hizo.
    @Test
    void elPlanVigenteIgnoraLosCambiosFuturosYLosAnulados() throws Exception {
        long moto = crear(admin, DON_ARCADIO).at("/motos/0/id").asLong();

        JsonNode cambio = json.readTree(enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.tipo").value("MENSUAL"))
                .andExpect(jsonPath("$.cambiosProgramados", hasSize(1)))
                .andExpect(jsonPath("$.cambiosProgramados[0].desde").value("2027-01-03"))
                .andReturn().getResponse().getContentAsString());
        long idCambio = cambio.at("/cambiosProgramados/0/id").asLong();

        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", moto, idCambio), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.tipo").value("MENSUAL"))
                .andExpect(jsonPath("$.cambiosProgramados", hasSize(0)));
        assertThat(jdbc.queryForObject("SELECT ANULADO_POR FROM parqueadero.PLAN_MOTO WHERE ID_PLAN_MOTO = ?",
                String.class, idCambio)).isNotBlank();

        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cambiosProgramados[0].desde").value("2027-01-03"));
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.tipo").value("POR_DIAS"))
                .andExpect(jsonPath("$.planVigente.desde").value("2026-12-14"))
                .andExpect(jsonPath("$.planesAnteriores[0].tipo").value("MENSUAL"))
                .andExpect(jsonPath("$.planesAnteriores[0].desde").value("2026-11-03"));
    }

    // D54(1): corregir anula la fila y crea otra, también la del alta cuando ya es un plan anterior; nada se borra.
    @Test
    void elAdminCorrigeUnPlanSinBorrarElRegistroAnterior() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long moto = arcadio.at("/motos/0/id").asLong();
        long delAlta = arcadio.at("/motos/0/planVigente/id").asLong();

        JsonNode corregida = json.readTree(enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta),
                admin, plan("MENSUAL", "2026-10-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.tipo").value("MENSUAL"))
                .andExpect(jsonPath("$.planVigente.desde").value("2026-10-03"))
                .andExpect(jsonPath("$.planesAnteriores", hasSize(0)))
                .andReturn().getResponse().getContentAsString());
        assertThat(jdbc.queryForObject("SELECT ANULADO_POR FROM parqueadero.PLAN_MOTO WHERE ID_PLAN_MOTO = ?",
                String.class, delAlta)).isNotBlank();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PLAN_MOTO WHERE ID_MOTO = ?",
                Integer.class, moto)).isEqualTo(2);

        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-14")).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, corregida.at("/planVigente/id").asLong()),
                admin, plan("POR_DIAS", "2026-10-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.desde").value("2026-12-14"))
                .andExpect(jsonPath("$.planesAnteriores", hasSize(1)))
                .andExpect(jsonPath("$.planesAnteriores[0].tipo").value("POR_DIAS"))
                .andExpect(jsonPath("$.planesAnteriores[0].desde").value("2026-10-03"));
    }

    // D54(1): la fecha de un tercer plan sigue ocupada y un plan anulado no se corrige.
    @Test
    void unaCorreccionQueChocaOEstaIncompletaSeRechaza() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long moto = arcadio.at("/motos/0/id").asLong();
        long delAlta = arcadio.at("/motos/0/planVigente/id").asLong();
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03")).andExpect(status().isOk());

        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, plan("MENSUAL", "2027-01-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.desde").value("Ya hay un plan desde esa fecha."));
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, "{\"tipo\":\"MENSUAL\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.desde").value("escriba la fecha de inicio"));
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, plan("MENSUAL", "2026-10-03"))
                .andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, plan("MENSUAL", "2026-09-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ese plan está anulado."));
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, 999_999), admin, plan("MENSUAL", "2026-09-03"))
                .andExpect(status().isNotFound());
    }

    // D54(2): de baja la moto o su cliente, el plan no se cambia, no se corrige y no se anula.
    @Test
    void deBajaElPlanNoSeToca() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long deBaja = arcadio.at("/motos/0/id").asLong();
        long otra = arcadio.at("/motos/1/id").asLong();
        long plan = arcadio.at("/motos/0/planVigente/id").asLong();
        long cambio = json.readTree(enviar(post("/api/motos/{id}/planes", deBaja), admin, plan("POR_DIAS", "2027-01-03"))
                .andReturn().getResponse().getContentAsString()).at("/cambiosProgramados/0/id").asLong();
        String motivo = "Está de baja: el plan no se cambia.";

        enviar(post("/api/motos/{id}/baja", deBaja), admin).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", deBaja), admin, plan("POR_DIAS", "2027-02-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", deBaja, plan), admin, plan("MENSUAL", "2026-10-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", deBaja, cambio), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));

        enviar(post("/api/clientes/{id}/baja", arcadio.get("id").asLong()), admin).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", otra), admin, plan("MENSUAL", "2027-01-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));
    }

    // D54(2): con el cliente de baja tampoco se corrige ni se anula el plan de sus motos, y el plan queda como estaba.
    @Test
    void conElClienteDeBajaElPlanNoSeCorrigeNiSeAnula() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long moto = arcadio.at("/motos/0/id").asLong();
        long vigente = arcadio.at("/motos/0/planVigente/id").asLong();
        long cambio = json.readTree(enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03"))
                .andReturn().getResponse().getContentAsString()).at("/cambiosProgramados/0/id").asLong();
        enviar(post("/api/clientes/{id}/baja", arcadio.get("id").asLong()), admin).andExpect(status().isOk());
        String motivo = "Está de baja: el plan no se cambia.";

        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, vigente), admin, plan("MENSUAL", "2026-10-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", moto, cambio), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(motivo));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PLAN_MOTO WHERE ID_MOTO = ? AND FECHA_ANULACION IS NULL",
                Integer.class, moto)).isEqualTo(2);
    }

    // D55: el primer plan, o su corrección, no empieza antes de enero de 2025, la entrada más antigua del cuaderno.
    @Test
    void elPrimerPlanNoEmpiezaAntesDelCuaderno() throws Exception {
        String motivo = "la fecha no puede ser anterior a enero de 2025";
        enviar(post("/api/clientes"), admin, DON_ARCADIO.replace("2026-11-03", "2024-12-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['motos[0].plan.desde']").value(motivo));
        enviar(post("/api/clientes"), admin, DON_ARCADIO.replace("2026-11-03", "0026-11-03"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['motos[0].plan.desde']").value(motivo));

        JsonNode arcadio = crear(admin, DON_ARCADIO.replace("2026-11-03", "2025-01-01"));
        long moto = arcadio.at("/motos/0/id").asLong();
        enviar(post("/api/clientes/{id}/motos", arcadio.get("id").asLong()), admin,
                "{\"descripcion\":\"AKT negra\",\"plan\":" + plan("MENSUAL", "2024-12-31") + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['plan.desde']").value(motivo));
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, arcadio.at("/motos/0/planVigente/id").asLong()),
                admin, plan("MENSUAL", "2024-12-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.desde").value(motivo));
    }

    // D55: el límite es inclusivo; el 1 de enero de 2025 pasa en la moto agregada.
    @Test
    void laMotoAgregadaPuedeEmpezarEl1DeEneroDe2025() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        enviar(post("/api/clientes/{id}/motos", arcadio.get("id").asLong()), admin,
                "{\"descripcion\":\"AKT negra\",\"plan\":" + plan("MENSUAL", "2025-01-01") + "}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.planVigente.desde").value("2025-01-01"));
    }

    // D55: el 1 de enero de 2025 también pasa al corregir un plan.
    @Test
    void laCorreccionPuedeEmpezarEl1DeEneroDe2025() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", arcadio.at("/motos/0/id").asLong(),
                arcadio.at("/motos/0/planVigente/id").asLong()), admin, plan("MENSUAL", "2025-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente.desde").value("2025-01-01"));
    }

    // D56: una moto puede quedar sin plan vigente porque su primer plan empieza en el futuro, en el alta o al corregirlo;
    // basta un plan sin anular, así que el único no se anula (RN-01).
    @Test
    void unaMotoPuedeQuedarSinPlanVigenteSiSuPrimerPlanEmpiezaDespues() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO.replace("2026-11-03", "2027-01-03"));
        long moto = arcadio.at("/motos/0/id").asLong();
        long unico = arcadio.at("/motos/0/cambiosProgramados/0/id").asLong();
        assertThat(arcadio.at("/motos/0/planVigente").isNull()).isTrue();
        assertThat(arcadio.at("/motos/0/cambiosProgramados/0/desde").asText()).isEqualTo("2027-01-03");
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", moto, unico), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Es el único plan de la moto: no se anula."));

        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", arcadio.at("/motos/1/id").asLong(),
                arcadio.at("/motos/1/planVigente/id").asLong()), admin, plan("POR_DIAS", "2027-02-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planVigente").value(nullValue()))
                .andExpect(jsonPath("$.cambiosProgramados[0].desde").value("2027-02-03"));
    }

    // CA8: cada 400 dice su campo (RNF-16).
    @Test
    void losDatosMalFormadosRespondenConSuCampo() throws Exception {
        enviar(post("/api/clientes"), admin, DON_ARCADIO.replace("Don Arcadio", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.alias").exists());
        enviar(post("/api/clientes"), admin, DON_ARCADIO.replace("3105550142", "31055501"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.telefono").exists());
        enviar(post("/api/clientes"), admin, DON_ARCADIO.replace("abc 12d", "AB-12"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['motos[0].placa']").value("la placa lleva 5 o 6 letras y números, como ABC12D"));
        enviar(post("/api/clientes"), admin, "{\"alias\":\"Don Arcadio\",\"motos\":[]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.motos").value("agregue al menos una moto"));
        enviar(post("/api/clientes"), admin, "{\"alias\":\"Don Arcadio\",\"motos\":[null]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['motos[0]']").value("complete los datos de la moto"));
        enviar(post("/api/clientes"), admin, "{\"alias\":\"Don Arcadio\",\"motos\":[{\"descripcion\":\"Boxer roja\"}]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['motos[0].plan']").value("elija el plan de la moto"));

        long moto = crear(admin, DON_ARCADIO).at("/motos/0/id").asLong();
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-13"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.desde").value("el cambio rige desde hoy o después"));
    }

    // CA8: los 409 que salen del servicio; el de la placa nombra al cliente que la tiene y su campo (D53(7)).
    @Test
    void losChoquesConLoQueYaExisteResponden409() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long idCliente = arcadio.get("id").asLong();
        long moto = arcadio.at("/motos/0/id").asLong();
        long planInicial = arcadio.at("/motos/0/planVigente/id").asLong();

        enviar(post("/api/clientes"), admin, cliente("Doña Rosa", "ABC12D"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos['motos[0].placa']").value("Esa placa ya está en una moto activa de Don Arcadio."));
        enviar(post("/api/clientes/{id}/motos", idCliente), admin,
                "{\"placa\":\"ABC12D\",\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-12-14\"}}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.placa").exists());

        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03")).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("MENSUAL", "2027-01-03"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.desde").value("Ya hay un plan desde esa fecha."));
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", moto, planInicial), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ese plan ya rige: no se anula."));

        JsonNode futura = crear(admin, """
                {"alias":"Doña Rosa","motos":[{"descripcion":"Scooter gris","plan":{"tipo":"MENSUAL","desde":"2027-02-01"}}]}""");
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", futura.at("/motos/0/id").asLong(),
                futura.at("/motos/0/cambiosProgramados/0/id").asLong()), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Es el único plan de la moto: no se anula."));

        enviar(post("/api/motos/{id}/baja", moto), admin).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/baja", moto), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La moto ya está de baja."));
        enviar(post("/api/clientes/{id}/baja", idCliente), admin).andExpect(status().isOk());
        enviar(post("/api/clientes/{id}/baja", idCliente), admin)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El cliente ya está de baja."));
        enviar(post("/api/clientes/{id}/motos", idCliente), admin,
                "{\"descripcion\":\"AKT negra\",\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-12-14\"}}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El cliente está de baja: no recibe motos."));
    }

    // D53(7): la placa de una moto de baja, o de una moto de un cliente de baja, se vuelve a usar.
    @Test
    void laPlacaDeUnaMotoOClienteDeBajaSeReutiliza() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        enviar(post("/api/motos/{id}/baja", arcadio.at("/motos/0/id").asLong()), admin).andExpect(status().isOk());
        JsonNode rosa = crear(admin, cliente("Doña Rosa", "ABC12D"));

        enviar(post("/api/clientes/{id}/baja", rosa.get("id").asLong()), admin).andExpect(status().isOk());
        crear(admin, cliente("Don Efraín", "abc12d"));
    }

    // RN-15: la baja de la última moto deja al cliente activo; el cliente de baja conserva sus motos (RF-04).
    @Test
    void laBajaDeLaUltimaMotoDejaActivoAlCliente() throws Exception {
        JsonNode rosa = crear(admin, cliente("Doña Rosa", "XYZ98"));
        long idCliente = rosa.get("id").asLong();

        enviar(post("/api/motos/{id}/baja", rosa.at("/motos/0/id").asLong()), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaBaja").value("2026-12-14"));
        enviar(get("/api/clientes/{id}", idCliente), admin)
                .andExpect(jsonPath("$.fechaBaja").value(nullValue()))
                .andExpect(jsonPath("$.motos[0].fechaBaja").value("2026-12-14"));
    }

    // D53(2): el OPERATOR da de alta un cliente con dos motos y su plan inicial, agrega otra a un cliente que ya
    // existe y edita los dos; el alta pide CLIENTES y MOTOS, nunca PLANES CREAR.
    @Test
    void elOperadorCreaYEditaClientesYMotos() throws Exception {
        JsonNode arcadio = crear(operador, DON_ARCADIO);
        long idCliente = arcadio.get("id").asLong();
        assertThat(arcadio.at("/motos/0/placa").asText()).isEqualTo("ABC12D");
        assertThat(arcadio.at("/motos/1/placa").isNull()).isTrue();

        enviar(post("/api/clientes/{id}/motos", idCliente), operador,
                "{\"placa\":\"XYZ98\",\"descripcion\":\"AKT negra\",\"plan\":{\"tipo\":\"POR_DIAS\",\"desde\":\"2026-12-14\"}}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.planVigente.tipo").value("POR_DIAS"));
        enviar(put("/api/clientes/{id}", idCliente), operador, "{\"alias\":\"Don Arcadio Pérez\",\"telefono\":\"\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alias").value("Don Arcadio Pérez"))
                .andExpect(jsonPath("$.telefono").value(nullValue()))
                .andExpect(jsonPath("$.motos", hasSize(3)));
        enviar(put("/api/motos/{id}", arcadio.at("/motos/1/id").asLong()), operador,
                "{\"placa\":\"def 34g\",\"descripcion\":\"Pulsar blanca del hijo\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placa").value("DEF34G"));
        enviar(get("/api/clientes"), operador).andExpect(status().isOk());
    }

    // CA7: cambiar, corregir o anular un plan y dar de baja son del ADMIN (D53(2), D54(1)).
    @Test
    void elOperadorNoCambiaNiAnulaPlanesNiDaDeBaja() throws Exception {
        JsonNode arcadio = crear(admin, DON_ARCADIO);
        long moto = arcadio.at("/motos/0/id").asLong();
        long cambio = json.readTree(enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2027-01-03"))
                .andReturn().getResponse().getContentAsString()).at("/cambiosProgramados/0/id").asLong();

        enviar(post("/api/motos/{id}/planes", moto), operador, plan("POR_DIAS", "2027-02-03"))
                .andExpect(status().isForbidden());
        enviar(post("/api/motos/{id}/planes/{idPlan}/anulacion", moto, cambio), operador)
                .andExpect(status().isForbidden());
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, cambio), operador, plan("MENSUAL", "2027-01-03"))
                .andExpect(status().isForbidden());
        enviar(post("/api/motos/{id}/baja", moto), operador).andExpect(status().isForbidden());
        enviar(post("/api/clientes/{id}/baja", arcadio.get("id").asLong()), operador).andExpect(status().isForbidden());
    }

    // Plan del paso 3: sin token, un cuerpo inválido no llega a la validación; responde 401 y no 400.
    @Test
    void sinTokenUnCuerpoInvalidoResponde401() throws Exception {
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content("{\"motos\":[]}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/motos/1/planes").contentType(MediaType.APPLICATION_JSON).content(plan("ANUAL", "ayer")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unClienteQueNoExisteResponde404() throws Exception {
        enviar(get("/api/clientes/{id}", 999_999), admin)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese cliente."));
    }
}

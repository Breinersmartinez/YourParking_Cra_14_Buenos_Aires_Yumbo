package com.example.parking_management.cuenta;

import com.example.parking_management.UsuariosDePrueba;
import com.example.parking_management.cuenta.casosdeuso.CambiosDePrecios;
import com.example.parking_management.cuenta.dominio.Concepto;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Precios de concepto y precios propios por la API (spec 03-precios-tarifas, 4.2 y 4.3; CA8 y CA9). «Hoy» es el
// 2026-12-17 de Bogotá, con un reloj fijo (RN-14). Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class PreciosApiTest {

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock relojDePrueba() {
            return new RelojAdelantable("2026-12-17T12:00:00");
        }
    }

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired CambiosDePrecios cambios;

    private String admin;
    private String operador;

    @BeforeEach
    void entrar() {
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
    }

    // La base H2 se comparte entre las pruebas.
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.PRECIO");
        jdbc.update("DELETE FROM parqueadero.PRECIO_PROPIO");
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

    private static String precio(String concepto, String valor, String desde) {
        return "{\"concepto\":\"" + concepto + "\",\"valor\":" + valor + ",\"desde\":\"" + desde + "\"}";
    }

    private JsonNode poner(String concepto, String valor, String desde) throws Exception {
        String cuerpo = enviar(post("/api/precios"), admin, precio(concepto, valor, desde))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo);
    }

    private long idMoto() throws Exception {
        String cuerpo = "{\"alias\":\"Doña Remedios\",\"motos\":[{\"placa\":\"\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"POR_DIAS\",\"desde\":\"2026-11-02\"}}]}";
        String respuesta = enviar(post("/api/clientes"), admin, cuerpo).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("motos").get(0).get("id").asLong();
    }

    private long idCliente(long idMoto) {
        return jdbc.queryForObject("SELECT ID_CLIENTE FROM parqueadero.MOTO WHERE ID_MOTO = ?", Long.class, idMoto);
    }

    @Test
    void sinPreciosLosCincoConceptosVienenSinVigente() throws Exception {
        enviar(get("/api/precios"), operador)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].concepto").value("MENSUALIDAD"))
                .andExpect(jsonPath("$[0].vigente").value(nullValue()))
                .andExpect(jsonPath("$[4].concepto").value("VISITA_24H"));
    }

    // CD-09: la mensualidad nueva queda programada y la vigente no cambia.
    @Test
    void elAdminPoneElPrimerPrecioYUnoProgramado() throws Exception {
        poner("MENSUALIDAD", "25000", "2026-01-01");
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "30000", "2027-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.concepto").value("MENSUALIDAD"))
                .andExpect(jsonPath("$.vigente.valor").value(25000))
                .andExpect(jsonPath("$.vigente.desde").value("2026-01-01"))
                .andExpect(jsonPath("$.programados[0].valor").value(30000))
                .andExpect(jsonPath("$.programados[0].desde").value("2027-01-01"));
    }

    // RF-24: el OPERATOR ve los precios y no los cambia.
    @Test
    void elOperatorVeYNoCambia() throws Exception {
        long id = poner("DIA_CLIENTE", "6000", "2025-03-05").get("vigente").get("id").asLong();

        enviar(get("/api/precios"), operador).andExpect(status().isOk());
        enviar(post("/api/precios"), operador, precio("DIA_CLIENTE", "7000", "2027-01-01")).andExpect(status().isForbidden());
        enviar(post("/api/precios/{id}/anulacion", id), operador).andExpect(status().isForbidden());
        enviar(post("/api/precios/{id}/correccion", id), operador, "{\"valor\":7000}").andExpect(status().isForbidden());
    }

    // RN-16, D57(3), D57(5): 400 con el campo.
    @Test
    void unValorOUnaFechaInvalidosDan400ConSuCampo() throws Exception {
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "0", "2026-01-01"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "1000001", "2026-01-01"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "25000.5", "2026-01-01"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "25000", "2024-12-31"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.desde").exists());
        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"desde\":\"2026-01-01\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        poner("MENSUALIDAD", "1000000", "2026-01-01");
        poner("DIA_CLIENTE", "1", "2026-01-01");
    }

    // D53(3): el primer precio puede ser pasado; los siguientes, de hoy en adelante y sin repetir fecha.
    @Test
    void unaFechaPasadaORepetidaDa409ConElCampoDesde() throws Exception {
        poner("VISITA_NOCHE", "3000", "2025-03-05");

        enviar(post("/api/precios"), admin, precio("VISITA_NOCHE", "3500", "2026-12-16"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.campos.desde").exists());
        poner("VISITA_NOCHE", "3500", "2026-12-17");
        enviar(post("/api/precios"), admin, precio("VISITA_NOCHE", "4000", "2026-12-17"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.campos.desde").value("Ya hay un precio desde esa fecha."));
    }

    // D57(6): con un cambio programado sin anular no se pone otro; se anula y se pone el nuevo.
    @Test
    void conUnCambioProgramadoElPrecioNuevoDa409HastaAnularlo() throws Exception {
        poner("MENSUALIDAD", "25000", "2026-01-01");
        long programado = poner("MENSUALIDAD", "30000", "2027-01-01").get("programados").get(0).get("id").asLong();

        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "28000", "2027-03-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.campos.desde").exists());

        enviar(post("/api/precios/{id}/anulacion", programado), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.programados", hasSize(0)))
                .andExpect(jsonPath("$.vigente.valor").value(25000));
        enviar(post("/api/precios"), admin, precio("MENSUALIDAD", "28000", "2027-01-01"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.programados[0].valor").value(28000));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO WHERE FECHA_ANULACION IS NOT NULL AND ANULADO_POR IS NOT NULL",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void unPrecioQueYaRigeNoSeAnula() throws Exception {
        long id = poner("VISITA_DIA", "3000", "2025-03-05").get("vigente").get("id").asLong();

        enviar(post("/api/precios/{id}/anulacion", id), admin).andExpect(status().isConflict());
        enviar(post("/api/precios/{id}/anulacion", 987654), admin).andExpect(status().isNotFound());
    }

    // D57(2), D54(1): corregir conserva la fecha, deja la fila anulada y no pasa por «hoy o después».
    @Test
    void corregirUnPrecioQueRigeConservaSuFecha() throws Exception {
        long id = poner("MENSUALIDAD", "2500", "2025-03-05").get("vigente").get("id").asLong();

        enviar(post("/api/precios/{id}/correccion", id), admin, "{\"valor\":25000}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vigente.valor").value(25000))
                .andExpect(jsonPath("$.vigente.desde").value("2025-03-05"))
                .andExpect(jsonPath("$.anteriores", hasSize(0)));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO WHERE CONCEPTO = 'MENSUALIDAD'", Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO WHERE FECHA_ANULACION IS NOT NULL", Integer.class)).isEqualTo(1);
        enviar(post("/api/precios/{id}/correccion", id), admin, "{\"valor\":26000}").andExpect(status().isConflict());
        enviar(post("/api/precios/{id}/correccion", id), admin, "{\"valor\":0}").andExpect(status().isBadRequest());
    }

    // El paso más riesgoso del plan: corregir es todo o nada. La base rechaza el valor 0 al crear la fila nueva, ya
    // con la vieja marcada como anulada; la transacción del caso de uso deja la vieja sin anular.
    @Test
    void siFallaLaFilaNuevaLaCorregidaNoQuedaAnulada() throws Exception {
        long id = poner("MENSUALIDAD", "25000", "2025-03-05").get("vigente").get("id").asLong();

        assertThatThrownBy(() -> cambios.corregirDeConcepto(id, BigDecimal.ZERO))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO WHERE FECHA_ANULACION IS NOT NULL", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO", Integer.class)).isEqualTo(1);
        enviar(get("/api/precios"), admin).andExpect(jsonPath("$[0].vigente.valor").value(25000));
    }

    // RF-17, CD-16: el precio propio es de la moto y no cambia la tarifa estándar.
    @Test
    void elAdminPoneYCorrigeElPrecioPropioDeUnaMoto() throws Exception {
        poner("DIA_CLIENTE", "6000", "2025-03-05");
        long moto = idMoto();

        enviar(get("/api/motos/{id}/precios", moto), operador)
                .andExpect(status().isOk()).andExpect(jsonPath("$.vigente").value(nullValue()));
        String puesto = enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vigente.valor").value(3000))
                .andReturn().getResponse().getContentAsString();
        long idPrecio = json.readTree(puesto).get("vigente").get("id").asLong();

        enviar(post("/api/motos/{id}/precios/{idPrecio}/correccion", moto, idPrecio), admin, "{\"valor\":3500}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vigente.valor").value(3500))
                .andExpect(jsonPath("$.vigente.desde").value("2026-11-02"));
        enviar(get("/api/precios"), admin).andExpect(jsonPath("$[1].vigente.valor").value(6000));
    }

    // RF-17: volver a la estándar es una fila sin valor; D57(6): con un cambio programado no se pone otro.
    @Test
    void volverALaEstandarYElCambioProgramadoDelPrecioPropio() throws Exception {
        long moto = idMoto();
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000,\"desde\":\"2026-11-02\"}").andExpect(status().isOk());

        String programado = enviar(post("/api/motos/{id}/precios", moto), admin, "{\"desde\":\"2027-01-01\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.programados[0].valor").value(nullValue()))
                .andReturn().getResponse().getContentAsString();
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":4000,\"desde\":\"2027-02-01\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.campos.desde").exists());

        long idCambio = json.readTree(programado).get("programados").get(0).get("id").asLong();
        enviar(post("/api/motos/{id}/precios/{idPrecio}/anulacion", moto, idCambio), admin)
                .andExpect(status().isOk()).andExpect(jsonPath("$.programados", hasSize(0)));
    }

    // RN-16, D57(3), D57(5): el precio propio tiene las mismas reglas de valor y de fecha que el de un concepto.
    @Test
    void unValorOUnaFechaInvalidosDelPrecioPropioDan400ConSuCampo() throws Exception {
        long moto = idMoto();

        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":0,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":1000001,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000.5,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.valor").exists());
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000,\"desde\":\"2024-12-31\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.desde").exists());
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.desde").exists());
        enviar(get("/api/motos/{id}/precios", moto), admin).andExpect(jsonPath("$.vigente").value(nullValue()));
    }

    // Corregir el precio propio también es todo o nada (D57(2)): la base rechaza el valor 0 al crear la fila nueva y la
    // transacción deja la vieja sin anular.
    @Test
    void siFallaLaFilaNuevaDelPrecioPropioLaCorregidaNoQuedaAnulada() throws Exception {
        long moto = idMoto();
        String puesto = enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long idPrecio = json.readTree(puesto).get("vigente").get("id").asLong();

        assertThatThrownBy(() -> cambios.corregirDeMoto(moto, idPrecio, BigDecimal.ZERO))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO_PROPIO WHERE FECHA_ANULACION IS NOT NULL", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM parqueadero.PRECIO_PROPIO", Integer.class)).isEqualTo(1);
        enviar(get("/api/motos/{id}/precios", moto), admin).andExpect(jsonPath("$.vigente.valor").value(3000));
    }

    @Test
    void elOperatorVeElPrecioPropioYNoLoCambia() throws Exception {
        long moto = idMoto();

        enviar(get("/api/motos/{id}/precios", moto), operador).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/precios", moto), operador, "{\"valor\":3000,\"desde\":\"2026-11-02\"}")
                .andExpect(status().isForbidden());
        enviar(post("/api/motos/{id}/precios/{idPrecio}/anulacion", moto, 1), operador).andExpect(status().isForbidden());
        enviar(post("/api/motos/{id}/precios/{idPrecio}/correccion", moto, 1), operador, "{\"valor\":3500}")
                .andExpect(status().isForbidden());
        enviar(get("/api/motos/{id}/precios", 987654), admin).andExpect(status().isNotFound());
    }

    // D54(2): de baja la moto o su cliente, el precio propio queda como estaba.
    @Test
    void deBajaLaMotoOSuClienteElPrecioPropioNoSeToca() throws Exception {
        long moto = idMoto();
        String puesto = enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":3000,\"desde\":\"2026-11-02\"}")
                .andReturn().getResponse().getContentAsString();
        long idPrecio = json.readTree(puesto).get("vigente").get("id").asLong();
        String motivo = "Está de baja: el precio propio no se cambia.";

        enviar(post("/api/motos/{id}/baja", moto), admin).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":4000,\"desde\":\"2027-01-01\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(motivo));
        enviar(post("/api/motos/{id}/precios/{idPrecio}/correccion", moto, idPrecio), admin, "{\"valor\":3500}")
                .andExpect(status().isConflict());
        enviar(post("/api/motos/{id}/precios/{idPrecio}/anulacion", moto, idPrecio), admin).andExpect(status().isConflict());
        enviar(get("/api/motos/{id}/precios", moto), admin).andExpect(jsonPath("$.vigente.valor").value(3000));
    }

    @Test
    void conElClienteDeBajaTampocoSeTocaElPrecioPropio() throws Exception {
        long moto = idMoto();
        enviar(post("/api/clientes/{id}/baja", idCliente(moto)), admin).andExpect(status().isOk());

        enviar(post("/api/motos/{id}/precios", moto), admin, "{\"valor\":4000,\"desde\":\"2027-01-01\"}")
                .andExpect(status().isConflict());
        assertThat(Concepto.values()).hasSize(5);
    }
}

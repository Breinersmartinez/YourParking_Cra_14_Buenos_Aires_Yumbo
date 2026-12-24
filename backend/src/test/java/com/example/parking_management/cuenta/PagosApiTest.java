package com.example.parking_management.cuenta;

import com.example.parking_management.UsuariosDePrueba;
import com.example.parking_management.model.user.User;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Registrar un pago por la API (spec 04-pagos, 4.2 y 4.3; CA8), con datos de la base. «Hoy» es el 20-nov-2026 de
// Bogotá; el cliente paga el 9 desde el 9-sep y la app cuenta desde el 1-sep, así que debe 9-sep, 9-oct y 9-nov
// ($75.000). Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class PagosApiTest {

    @TestConfiguration
    static class RelojDelPago {
        @Bean
        @Primary
        RelojAdelantable relojDePrueba() {
            return new RelojAdelantable("2026-11-20T10:00:00");
        }
    }

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired RelojAdelantable reloj;

    private User usuarioOperador;
    private String admin;
    private String operador;
    private long cliente;
    private long marta;
    private long nequi;

    @BeforeEach
    void preparar() throws Exception {
        reloj.fijar("2026-11-20T10:00:00");
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        usuarioOperador = usuarios.crear(Role.OPERATOR, true);
        operador = usuarios.token(usuarioOperador);
        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"valor\":25000,\"desde\":\"2026-01-01\"}")
                .andExpect(status().isOk());
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-09-01\"}").andExpect(status().isOk());
        String alta = "{\"alias\":\"Hermanos Ruiz\",\"motos\":[{\"placa\":\"ABC12D\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-09-09\"}}]}";
        cliente = id(enviar(post("/api/clientes"), admin, alta).andExpect(status().isCreated()));
        marta = id(enviar(post("/api/receptores"), admin, "{\"nombre\":\"Marta\"}").andExpect(status().isCreated()));
        nequi = jdbc.queryForObject("SELECT ID_CANAL FROM parqueadero.CANAL_TRANSFERENCIA WHERE NOMBRE = 'Nequi'", Long.class);
    }

    // La base H2 se comparte entre las pruebas: todo vuelve a como lo dejan las migraciones.
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.PAGO");
        jdbc.update("DELETE FROM parqueadero.CARGO");
        jdbc.update("DELETE FROM parqueadero.PRECIO");
        jdbc.update("DELETE FROM parqueadero.PLAN_MOTO");
        jdbc.update("DELETE FROM parqueadero.MOTO");
        jdbc.update("DELETE FROM parqueadero.CLIENTE");
        jdbc.update("DELETE FROM parqueadero.RECEPTOR");
        jdbc.update("UPDATE parqueadero.CANAL_TRANSFERENCIA SET ACTIVO = TRUE");
        jdbc.update("UPDATE parqueadero.NEGOCIO SET CUENTA_DESDE = NULL, CREADO_POR = NULL, FECHA_CREACION = NULL,"
                + " ULTIMA_MODIFICACION_POR = NULL, ULTIMA_MODIFICACION_DATE = NULL WHERE ID = 1");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private long id(ResultActions respuesta) throws Exception {
        return json.readTree(respuesta.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String ruta() {
        return "/api/clientes/" + cliente + "/pagos";
    }

    private String pago(Object monto, String fecha, String metodo, Object idCanal, Object idReceptor, String nota) {
        return "{\"monto\":" + monto + ",\"fecha\":" + (fecha == null ? "null" : "\"" + fecha + "\"")
                + ",\"metodo\":" + (metodo == null ? "null" : "\"" + metodo + "\"") + ",\"idCanal\":" + idCanal
                + ",\"idReceptor\":" + idReceptor + ",\"nota\":" + (nota == null ? "null" : "\"" + nota + "\"") + "}";
    }

    private String efectivo(Object monto) {
        return pago(monto, "2026-11-20", "EFECTIVO", null, marta, null);
    }

    // CD-07 y CD-17 por la API: $70.000 cubren 9-sep y 9-oct y dejan el 9-nov con $5.000 por pagar y 11 días.
    @Test
    void elAdminRegistraYLaCuentaCambia() throws Exception {
        enviar(post(ruta()), admin, pago(70000, "2026-11-20", "TRANSFERENCIA", nequi, marta, "  ref 4821  "))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(5000))
                .andExpect(jsonPath("$.cargos[0].fecha").value("2026-11-09"))
                .andExpect(jsonPath("$.cargos[0].estado").value("PARCIAL"))
                .andExpect(jsonPath("$.cargos[0].falta").value(5000))
                .andExpect(jsonPath("$.cargos[0].diasDeAtraso").value(11))
                .andExpect(jsonPath("$.cargos[1].estado").value("PAGADO"))
                .andExpect(jsonPath("$.cargos[2].estado").value("PAGADO"))
                .andExpect(jsonPath("$.pagos", hasSize(1)))
                .andExpect(jsonPath("$.pagos[0].monto").value(70000))
                .andExpect(jsonPath("$.pagos[0].metodo").value("TRANSFERENCIA"))
                .andExpect(jsonPath("$.pagos[0].canal").value("Nequi"))
                .andExpect(jsonPath("$.pagos[0].recibio").value("Marta"))
                .andExpect(jsonPath("$.pagos[0].nota").value("ref 4821"));
    }

    // CD-06 por la API: lo que sobra queda a favor (saldo negativo). Un pago anulado no cuenta (RN-10).
    @Test
    void loQueSobraQuedaAFavorYUnPagoAnuladoNoCuenta() throws Exception {
        enviar(post(ruta()), admin, efectivo(100000)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(-25000))
                .andExpect(jsonPath("$.cargos[0].estado").value("PAGADO"));

        jdbc.update("UPDATE parqueadero.PAGO SET FECHA_ANULACION = CURRENT_TIMESTAMP, ANULADO_POR = 'admin',"
                + " MOTIVO_ANULACION = 'prueba'");
        mvc.perform(get("/api/clientes/" + cliente + "/cuenta").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(75000))
                .andExpect(jsonPath("$.pagos", hasSize(0)))
                .andExpect(jsonPath("$.cargos[0].estado").value("DEBE"));
    }

    // D58(9), D60(3), RF-27: el OPERATOR registra; el pago guarda como quien registró al usuario de la sesión, que
    // no es quien recibió el dinero.
    @Test
    void elPagoGuardaQuienLoRegistroDistintoDeQuienRecibio() throws Exception {
        enviar(post(ruta()), operador, efectivo(25000)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(50000))
                .andExpect(jsonPath("$.pagos[0].canal").value(nullValue()))
                .andExpect(jsonPath("$.pagos[0].nota").value(nullValue()));

        Map<String, Object> fila = jdbc.queryForMap("SELECT CREADO_POR, ID_RECEPTOR FROM parqueadero.PAGO");
        assertThat(fila.get("CREADO_POR")).isEqualTo(usuarioOperador.getUsername());
        assertThat(((Number) fila.get("ID_RECEPTOR")).longValue()).isEqualTo(marta);
    }

    // RNF-16: cada campo con su mensaje, bajo su casilla.
    @Test
    void losDatosInvalidosDan400ConSuCampo() throws Exception {
        enviar(post(ruta()), admin, efectivo(null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.monto").value("Escriba el monto."));
        for (Object monto : new Object[]{0, 1000001, 25000.5}) {
            enviar(post(ruta()), admin, efectivo(monto)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.monto").value("El monto va de $1 a $1.000.000."));
        }
        enviar(post(ruta()), admin, pago(25000, null, "EFECTIVO", null, marta, null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.fecha").value("Escriba la fecha."));
        enviar(post(ruta()), admin, pago(25000, "2024-12-31", "EFECTIVO", null, marta, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.fecha").value("La fecha no puede ser antes del 1 ene 2025."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", null, null, marta, null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.metodo").value("Elija cómo pagó."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "EFECTIVO", null, null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.idReceptor").value("Elija quién recibió el dinero."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "EFECTIVO", nequi, marta, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.canalSoloConTransferencia").value("El canal va solo con transferencia."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "EFECTIVO", null, marta, "x".repeat(201)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nota").value("La nota va hasta 200 letras."));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PAGO", Integer.class)).isZero();
    }

    // D58(10), CD-12: a las 11:30 p. m. de Bogotá todavía es el 20; el 21 es futuro aunque en UTC ya sea el 21.
    @Test
    void laFechaFuturaDa409YHoyEsElDeBogota() throws Exception {
        reloj.fijar("2026-11-20T23:30:00");
        enviar(post(ruta()), admin, pago(25000, "2026-11-21", "EFECTIVO", null, marta, null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.fecha").value("La fecha no puede ser después de hoy."));
        enviar(post(ruta()), admin, efectivo(25000)).andExpect(status().isCreated());
    }

    // D59: quien ya no recibe pagos y el canal desactivado no entran en un pago nuevo.
    @Test
    void personaOCanalDesactivadoDan409ConSuCampo() throws Exception {
        enviar(post("/api/canales/" + nequi + "/desactivacion"), admin, "").andExpect(status().isOk());
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "TRANSFERENCIA", nequi, marta, null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.idCanal").value("Ese canal está desactivado."));

        enviar(post("/api/receptores/" + marta + "/desactivacion"), admin, "").andExpect(status().isOk());
        enviar(post(ruta()), admin, efectivo(25000)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos.idReceptor").value("Esa persona ya no recibe pagos."));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PAGO", Integer.class)).isZero();
    }

    @Test
    void clientePersonaOCanalQueNoExistenDan404() throws Exception {
        enviar(post("/api/clientes/999999/pagos"), admin, efectivo(25000)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese cliente."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "EFECTIVO", null, 999999, null))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe esa persona."));
        enviar(post(ruta()), admin, pago(25000, "2026-11-20", "TRANSFERENCIA", 999999, marta, null))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese canal."));
    }

    // RF-04, RN-10: un cliente de baja también paga lo que debe.
    @Test
    void unClienteDeBajaPagaLoQueDebe() throws Exception {
        enviar(post("/api/clientes/" + cliente + "/baja"), admin, "").andExpect(status().isOk());
        enviar(post(ruta()), admin, efectivo(75000)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(0));
    }

    @Test
    void sinTokenDa401() throws Exception {
        mvc.perform(post(ruta()).contentType(MediaType.APPLICATION_JSON).content(efectivo(25000)))
                .andExpect(status().isUnauthorized());
    }
}

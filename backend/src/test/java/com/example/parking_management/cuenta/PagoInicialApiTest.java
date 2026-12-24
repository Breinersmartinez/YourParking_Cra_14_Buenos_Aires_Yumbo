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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// El primer pago en el alta (spec 04-pago-inicial, 4.2 y 4.3; CA6 a CA8). «Hoy» es el 20-nov-2026 de Bogotá, la
// mensualidad vale $25.000 y la app cuenta desde el 1-sep. Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class PagoInicialApiTest {

    @TestConfiguration
    static class RelojDelAlta {
        @Bean
        @Primary
        RelojAdelantable relojDePrueba() {
            return new RelojAdelantable("2026-11-20T10:00:00");
        }
    }

    private static final String MOTO =
            "{\"placa\":\"ABC12D\",\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-11-20\"}}";
    private static final String OTRA_MOTO = "{\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-11-20\"}}";

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired RelojAdelantable reloj;

    private String admin;
    private String operador;
    private long marta;

    @BeforeEach
    void preparar() throws Exception {
        reloj.fijar("2026-11-20T10:00:00");
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"valor\":25000,\"desde\":\"2026-01-01\"}")
                .andExpect(status().isOk());
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-09-01\"}").andExpect(status().isOk());
        marta = id(enviar(post("/api/receptores"), admin, "{\"nombre\":\"Marta\"}").andExpect(status().isCreated()));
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
        jdbc.update("UPDATE parqueadero.NEGOCIO SET CUENTA_DESDE = NULL, CREADO_POR = NULL, FECHA_CREACION = NULL,"
                + " ULTIMA_MODIFICACION_POR = NULL, ULTIMA_MODIFICACION_DATE = NULL WHERE ID = 1");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo));
    }

    private long id(ResultActions respuesta) throws Exception {
        return json.readTree(respuesta.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String alta(String motos, String pagoInicial) {
        return "{\"alias\":\"Familia Mora\",\"motos\":[" + motos + "]"
                + (pagoInicial == null ? "" : ",\"pagoInicial\":" + pagoInicial) + "}";
    }

    private String pago(Object monto, String fecha, Object idReceptor) {
        return "{\"monto\":" + monto + ",\"fecha\":\"" + fecha + "\",\"metodo\":\"EFECTIVO\",\"idCanal\":null,"
                + "\"idReceptor\":" + idReceptor + ",\"nota\":null}";
    }

    private ResultActions cuenta(long cliente) throws Exception {
        return mvc.perform(get("/api/clientes/" + cliente + "/cuenta").header("Authorization", admin));
    }

    private List<Integer> filas() {
        return List.of("CLIENTE", "MOTO", "PLAN_MOTO", "CARGO", "PAGO").stream()
                .map(t -> jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero." + t, Integer.class)).toList();
    }

    // CD-18: alta del 20-nov con $25.000; el primer ciclo queda pagado y el siguiente cargo llega el 20-dic.
    @Test
    void elPrimerPagoCubreElPrimerMes() throws Exception {
        long cliente = id(enviar(post("/api/clientes"), admin, alta(MOTO, pago(25000, "2026-11-20", marta)))
                .andExpect(status().isCreated()));
        cuenta(cliente).andExpect(jsonPath("$.cargos", hasSize(1)))
                .andExpect(jsonPath("$.cargos[0].fecha").value("2026-11-20"))
                .andExpect(jsonPath("$.cargos[0].estado").value("PAGADO"))
                .andExpect(jsonPath("$.saldo").value(0))
                .andExpect(jsonPath("$.pagos", hasSize(1)))
                .andExpect(jsonPath("$.pagos[0].recibio").value("Marta"));
        reloj.fijar("2026-12-19T10:00:00");
        cuenta(cliente).andExpect(jsonPath("$.cargos", hasSize(1))).andExpect(jsonPath("$.saldo").value(0));
        reloj.fijar("2026-12-20T10:00:00");
        cuenta(cliente).andExpect(jsonPath("$.cargos", hasSize(2))).andExpect(jsonPath("$.saldo").value(25000));
    }

    // D64(1): con dos motos mensuales, dos mensualidades; el pago las cubre a las dos (D58(2)).
    @Test
    void conDosMotosCubreLasDos() throws Exception {
        long cliente = id(enviar(post("/api/clientes"), admin,
                alta(MOTO + "," + OTRA_MOTO, pago(50000, "2026-11-20", marta))).andExpect(status().isCreated()));
        cuenta(cliente).andExpect(jsonPath("$.cargos", hasSize(2)))
                .andExpect(jsonPath("$.cargos[0].estado").value("PAGADO"))
                .andExpect(jsonPath("$.cargos[1].estado").value("PAGADO"))
                .andExpect(jsonPath("$.saldo").value(0));
    }

    // D58(3): el pago es opcional; sin él, el alta queda como antes y debe su primer mes.
    @Test
    void sinPagoInicialElAltaQuedaComoAntes() throws Exception {
        long cliente = id(enviar(post("/api/clientes"), admin, alta(MOTO, null)).andExpect(status().isCreated()));
        cuenta(cliente).andExpect(jsonPath("$.saldo").value(25000)).andExpect(jsonPath("$.pagos", hasSize(0)));
    }

    // D58(3), RNF-25: si el pago no pasa, no queda nada, y el error va bajo su casilla de «Primer pago».
    @Test
    void siElPagoNoPasaNoQuedaNada() throws Exception {
        long julian = id(enviar(post("/api/receptores"), admin, "{\"nombre\":\"Julián\"}")
                .andExpect(status().isCreated()));
        enviar(post("/api/receptores/" + julian + "/desactivacion"), admin, "{}").andExpect(status().isOk());
        List<Integer> antes = filas();
        enviar(post("/api/clientes"), admin, alta(MOTO, pago(25000, "2026-11-20", julian)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos['pagoInicial.idReceptor']").value("Esa persona ya no recibe pagos."));
        enviar(post("/api/clientes"), admin, alta(MOTO, pago(25000, "2026-11-21", marta)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos['pagoInicial.fecha']").value("La fecha no puede ser después de hoy."));
        enviar(post("/api/clientes"), admin, alta(MOTO, pago(0, "2026-11-20", marta)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['pagoInicial.monto']").value("El monto va de $1 a $1.000.000."));
        assertThat(filas()).isEqualTo(antes).containsOnly(0);
    }

    // D58(9), D64(4): el OPERATOR da de alta con pago y lee la fecha de inicio para mostrar «Primer pago».
    @Test
    void elOperatorDaDeAltaConPagoYLeeLaFecha() throws Exception {
        long cliente = id(enviar(post("/api/clientes"), operador, alta(MOTO, pago(25000, "2026-11-20", marta)))
                .andExpect(status().isCreated()));
        cuenta(cliente).andExpect(jsonPath("$.saldo").value(0));
        mvc.perform(get("/api/negocio/cuenta-desde").header("Authorization", operador)).andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value("2026-09-01"));
    }
}

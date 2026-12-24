package com.example.parking_management.cuenta;

import com.example.parking_management.UsuariosDePrueba;
import com.example.parking_management.model.user.enums.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// El cuaderno y lo recaudado por la API (spec 04-cuaderno-api, 4.3; CA7). «Hoy» es el 20-nov-2026 de Bogotá y la
// mensualidad es de $25.000. Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class CuadernoApiTest {

    @TestConfiguration
    static class RelojDelCuaderno {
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
    @Autowired EntityManagerFactory fabrica;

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
        jdbc.update("UPDATE parqueadero.NEGOCIO SET CUENTA_DESDE = NULL, UMBRAL_ATRASO = 5, CREADO_POR = NULL,"
                + " FECHA_CREACION = NULL, ULTIMA_MODIFICACION_POR = NULL, ULTIMA_MODIFICACION_DATE = NULL"
                + " WHERE ID = 1");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token) throws Exception {
        return mvc.perform(peticion.header("Authorization", token));
    }

    private long id(ResultActions respuesta) throws Exception {
        return json.readTree(respuesta.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private void usarDesdeSeptiembre() throws Exception {
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-09-01\"}").andExpect(status().isOk());
    }

    // Sin placa: es opcional (D53(9)) y así ninguna se repite.
    private long clienteMensual(String alias, String desde) throws Exception {
        String alta = "{\"alias\":\"" + alias + "\",\"motos\":[{\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"" + desde + "\"}}]}";
        return id(enviar(post("/api/clientes"), admin, alta).andExpect(status().isCreated()));
    }

    private void pagar(long cliente, int monto, String fecha, long receptor) throws Exception {
        String pago = "{\"monto\":" + monto + ",\"fecha\":\"" + fecha + "\",\"metodo\":\"EFECTIVO\",\"idCanal\":null,"
                + "\"idReceptor\":" + receptor + ",\"nota\":null}";
        enviar(post("/api/clientes/{id}/pagos", cliente), admin, pago).andExpect(status().isCreated());
    }

    // D62(1), CD-17, CD-24: septiembre pagado; octubre y noviembre sin pagar, con 42 y 11 días, ATRASADO. Lo leen el
    // ADMIN y el OPERATOR (D58(9)).
    @Test
    void elAdminYElOperadorLeenElCuaderno() throws Exception {
        usarDesdeSeptiembre();
        long ruiz = clienteMensual("Hermanos Ruiz", "2026-09-09");
        pagar(ruiz, 25000, "2026-11-20", marta);

        for (String token : List.of(admin, operador)) {
            enviar(get("/api/cuaderno"), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cuentaDesde").value("2026-09-01"))
                    .andExpect(jsonPath("$.umbral").value(5))
                    .andExpect(jsonPath("$.meses", contains("2026-09", "2026-10", "2026-11")))
                    .andExpect(jsonPath("$.filas", hasSize(1)))
                    .andExpect(jsonPath("$.filas[0].idCliente").value(ruiz))
                    .andExpect(jsonPath("$.filas[0].alias").value("Hermanos Ruiz"))
                    .andExpect(jsonPath("$.filas[0].diasDePago", contains(9)))
                    .andExpect(jsonPath("$.filas[0].saldo").value(50000))
                    .andExpect(jsonPath("$.filas[0].diasDeAtraso").value(42))
                    .andExpect(jsonPath("$.filas[0].atraso").value("ATRASADO"))
                    .andExpect(jsonPath("$.filas[0].celdas", hasSize(3)))
                    .andExpect(jsonPath("$.filas[0].celdas[0].estado").value("PAGADO"))
                    .andExpect(jsonPath("$.filas[0].celdas[0].atraso").value(nullValue()))
                    .andExpect(jsonPath("$.filas[0].celdas[1].estado").value("DEBE"))
                    .andExpect(jsonPath("$.filas[0].celdas[1].diasDeAtraso").value(42))
                    .andExpect(jsonPath("$.filas[0].celdas[2].estado").value("DEBE"))
                    .andExpect(jsonPath("$.filas[0].celdas[2].falta").value(25000))
                    .andExpect(jsonPath("$.filas[0].celdas[2].diasDeAtraso").value(11))
                    .andExpect(jsonPath("$.filas[0].celdas[2].atraso").value("ATRASADO"));
        }
    }

    // CD-14, D62(2), D62(4), D62(7): lo pagado de más saca diciembre ADELANTADO y suma ese mes al cuaderno; la fila
    // del día 15 va después y sus meses sin mensualidad quedan vacíos. D63(8), D63(9): un mes sin mensualidad cuyo día
    // de pago aún no llega dice cuándo vence; antes del primer día de pago, no.
    @Test
    void loPagadoDeMasSaleAdelantado() throws Exception {
        usarDesdeSeptiembre();
        long mora = clienteMensual("Familia Mora", "2026-11-15");
        long ruiz = clienteMensual("Hermanos Ruiz", "2026-09-09");
        long luz = clienteMensual("Luz Dary", "2026-09-28");
        pagar(ruiz, 100000, "2026-11-20", marta);

        enviar(get("/api/cuaderno"), operador)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meses", contains("2026-09", "2026-10", "2026-11", "2026-12")))
                .andExpect(jsonPath("$.filas[0].idCliente").value(ruiz))
                .andExpect(jsonPath("$.filas[0].saldo").value(-25000))
                .andExpect(jsonPath("$.filas[0].atraso").value(nullValue()))
                .andExpect(jsonPath("$.filas[0].celdas[2].estado").value("PAGADO"))
                .andExpect(jsonPath("$.filas[0].fechaBaja").value(nullValue()))
                .andExpect(jsonPath("$.filas[0].celdas[3].estado").value("ADELANTADO"))
                .andExpect(jsonPath("$.filas[0].celdas[3].vence").value(nullValue()))
                .andExpect(jsonPath("$.filas[1].idCliente").value(mora))
                .andExpect(jsonPath("$.filas[1].celdas[0].estado").value(nullValue()))
                .andExpect(jsonPath("$.filas[1].celdas[0].vence").value(nullValue()))
                .andExpect(jsonPath("$.filas[1].celdas[2].estado").value("DEBE"))
                .andExpect(jsonPath("$.filas[1].celdas[2].diasDeAtraso").value(5))
                .andExpect(jsonPath("$.filas[1].celdas[2].atraso").value("POR_COBRAR"))
                .andExpect(jsonPath("$.filas[1].celdas[3].estado").value(nullValue()))
                .andExpect(jsonPath("$.filas[1].celdas[3].vence").value("2026-12-15"))
                .andExpect(jsonPath("$.filas[2].idCliente").value(luz))
                .andExpect(jsonPath("$.filas[2].celdas[1].estado").value("DEBE"))
                .andExpect(jsonPath("$.filas[2].celdas[2].estado").value(nullValue()))
                .andExpect(jsonPath("$.filas[2].celdas[2].vence").value("2026-11-28"));
    }

    // D58(8), CD-29: sin la fecha de inicio no se genera nada y no hay meses.
    @Test
    void sinFechaDeInicioNoGeneraNada() throws Exception {
        clienteMensual("Hermanos Ruiz", "2026-09-09");

        enviar(get("/api/cuaderno"), operador)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value(nullValue()))
                .andExpect(jsonPath("$.meses", hasSize(0)))
                .andExpect(jsonPath("$.filas[0].saldo").value(0));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO", Integer.class)).isZero();
    }

    // CD-22, RNF-25: cuatro aperturas a la vez generan los tres cargos una sola vez, y todas responden.
    @Test
    void dosAperturasALaVezNoDuplican() throws Exception {
        usarDesdeSeptiembre();
        clienteMensual("Hermanos Ruiz", "2026-09-09");
        int peticiones = 4;
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(peticiones);
        List<Future<Integer>> respuestas = new ArrayList<>();
        for (int i = 0; i < peticiones; i++) {
            Callable<Integer> abrir = () -> {
                salida.await();
                return enviar(get("/api/cuaderno"), operador).andReturn().getResponse().getStatus();
            };
            respuestas.add(hilos.submit(abrir));
        }
        salida.countDown();
        for (Future<Integer> respuesta : respuestas) {
            assertThat(respuesta.get()).isEqualTo(200);
        }
        hilos.shutdown();

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO", Integer.class)).isEqualTo(3);
    }

    // RNF-24: abrir el cuaderno hace las mismas consultas con 3 clientes que con 30. Se cuenta la segunda apertura,
    // cuando ya no hay nada que generar.
    @Test
    void lasConsultasSonLasMismasConTresYConTreintaClientes() throws Exception {
        usarDesdeSeptiembre();
        agregarClientes(0, 3);
        long conTres = consultasAlAbrir();
        agregarClientes(3, 30);
        long conTreinta = consultasAlAbrir();

        assertThat(conTres).isPositive();
        assertThat(conTreinta).isEqualTo(conTres);
    }

    private void agregarClientes(int desde, int hasta) throws Exception {
        for (int i = desde; i < hasta; i++) {
            long cliente = clienteMensual("Vecino " + (i + 1), String.format("2026-09-%02d", i % 28 + 1));
            pagar(cliente, 25000, "2026-11-20", marta);
        }
        enviar(get("/api/cuaderno"), operador).andExpect(status().isOk());
    }

    private long consultasAlAbrir() throws Exception {
        Statistics estadisticas = fabrica.unwrap(SessionFactory.class).getStatistics();
        estadisticas.setStatisticsEnabled(true);
        try {
            estadisticas.clear();
            enviar(get("/api/cuaderno"), operador).andExpect(status().isOk());
            return estadisticas.getPrepareStatementCount();
        } finally {
            estadisticas.setStatisticsEnabled(false);
        }
    }

    // CD-23: en noviembre, Marta recibe dos pagos de $25.000 y Julián uno de $50.000; el anulado y el de octubre no
    // cuentan. Lo leen el ADMIN y el OPERATOR (D62(6)); sin mes, es el de hoy.
    @Test
    void loRecaudadoPorPersona() throws Exception {
        usarDesdeSeptiembre();
        long julian = id(enviar(post("/api/receptores"), admin, "{\"nombre\":\"Julián\"}")
                .andExpect(status().isCreated()));
        long ruiz = clienteMensual("Hermanos Ruiz", "2026-09-09");
        pagar(ruiz, 30000, "2026-10-30", julian);
        pagar(ruiz, 25000, "2026-11-10", marta);
        pagar(ruiz, 25000, "2026-11-20", marta);
        pagar(ruiz, 50000, "2026-11-15", julian);
        pagar(ruiz, 25000, "2026-11-18", marta);
        long anulado = jdbc.queryForObject("SELECT MAX(ID_PAGO) FROM parqueadero.PAGO", Long.class);
        enviar(post("/api/clientes/{id}/pagos/{idPago}/anulacion", ruiz, anulado), admin,
                "{\"motivo\":\"Se anotó dos veces\"}").andExpect(status().isOk());

        for (String ruta : List.of("/api/pagos/recaudado?mes=2026-11", "/api/pagos/recaudado")) {
            for (String token : List.of(admin, operador)) {
                enviar(get(ruta), token)
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.mes").value("2026-11"))
                        .andExpect(jsonPath("$.total").value(100000))
                        .andExpect(jsonPath("$.porPersona", hasSize(2)))
                        .andExpect(jsonPath("$.porPersona[0].idReceptor").value(julian))
                        .andExpect(jsonPath("$.porPersona[0].nombre").value("Julián"))
                        .andExpect(jsonPath("$.porPersona[0].total").value(50000))
                        .andExpect(jsonPath("$.porPersona[1].nombre").value("Marta"))
                        .andExpect(jsonPath("$.porPersona[1].total").value(50000));
            }
        }
        enviar(get("/api/pagos/recaudado?mes=2026-10"), operador)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(30000));
    }

    // D63(7), D62(5): el ADMIN cambia el umbral y el cuaderno lo usa al abrirse; va de 1 a 30 y el OPERATOR no lo ve ni
    // lo cambia (D50(5)). Familia Mora paga el 12: el 20-nov lleva 8 días, ATRASADO con 5 y POR_COBRAR con 8.
    @Test
    void elAdminCambiaElUmbralYElCuadernoLoUsa() throws Exception {
        usarDesdeSeptiembre();
        clienteMensual("Familia Mora", "2026-11-12");
        enviar(get("/api/negocio/umbral-atraso"), admin).andExpect(status().isOk())
                .andExpect(jsonPath("$.umbral").value(5));
        enviar(get("/api/cuaderno"), admin).andExpect(jsonPath("$.filas[0].atraso").value("ATRASADO"));

        enviar(put("/api/negocio/umbral-atraso"), admin, "{\"umbral\":8}").andExpect(status().isOk())
                .andExpect(jsonPath("$.umbral").value(8));
        enviar(get("/api/cuaderno"), operador)
                .andExpect(jsonPath("$.umbral").value(8))
                .andExpect(jsonPath("$.filas[0].diasDeAtraso").value(8))
                .andExpect(jsonPath("$.filas[0].atraso").value("POR_COBRAR"));

        for (String cuerpo : List.of("{\"umbral\":0}", "{\"umbral\":31}", "{\"umbral\":null}", "{}")) {
            enviar(put("/api/negocio/umbral-atraso"), admin, cuerpo)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.umbral").value("Escriba un número de días de 1 a 30."));
        }
        enviar(get("/api/negocio/umbral-atraso"), operador).andExpect(status().isForbidden());
        enviar(put("/api/negocio/umbral-atraso"), operador, "{\"umbral\":3}").andExpect(status().isForbidden());
        enviar(get("/api/negocio/umbral-atraso"), admin).andExpect(jsonPath("$.umbral").value(8));
    }

    // D55: el mes va como 2026-11 y no antes de enero de 2025.
    @Test
    void elMesMalEscritoDa400() throws Exception {
        for (String mes : List.of("2026-13", "noviembre", "2024-12", "2026-1")) {
            enviar(get("/api/pagos/recaudado").param("mes", mes), operador)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.mes").value("Escriba el mes como 2026-11, desde 2025-01."));
        }
    }
}

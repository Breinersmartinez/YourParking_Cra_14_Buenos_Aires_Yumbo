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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// La cuenta del cliente y la fecha de inicio por la API (spec 04-cargos-y-saldo, 4.2 y 4.3; CA7 y CA8), con datos de
// la base. «Hoy» es el 12-nov-2026 de Bogotá y el reloj se mueve a mano (RN-14). Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class CuentaApiTest {

    @TestConfiguration
    static class RelojDeLaCuenta {
        @Bean
        @Primary
        RelojAdelantable relojDePrueba() {
            return new RelojAdelantable("2026-11-12T10:00:00");
        }
    }

    private static final String INICIO = "{\"cuentaDesde\":\"2026-09-01\"}";

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired RelojAdelantable reloj;

    private String admin;
    private String operador;

    @BeforeEach
    void entrar() throws Exception {
        reloj.fijar("2026-11-12T10:00:00");
        admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"valor\":25000,\"desde\":\"2026-01-01\"}")
                .andExpect(status().isOk());
    }

    // La base H2 se comparte entre las pruebas: la fila de NEGOCIO vuelve a como la deja V2, auditoría incluida.
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM parqueadero.CARGO");
        jdbc.update("DELETE FROM parqueadero.PRECIO");
        jdbc.update("DELETE FROM parqueadero.PLAN_MOTO");
        jdbc.update("DELETE FROM parqueadero.MOTO");
        jdbc.update("DELETE FROM parqueadero.CLIENTE");
        jdbc.update("UPDATE parqueadero.NEGOCIO SET CUENTA_DESDE = NULL, CREADO_POR = NULL, FECHA_CREACION = NULL,"
                + " ULTIMA_MODIFICACION_POR = NULL, ULTIMA_MODIFICACION_DATE = NULL WHERE ID = 1");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token) throws Exception {
        return mvc.perform(peticion.header("Authorization", token));
    }

    // Plan mensual del día 9 desde el 9-ene-2026 (CD-28).
    private long clienteMensualDelDia9() throws Exception {
        String cuerpo = "{\"alias\":\"Hermanos Ruiz\",\"motos\":[{\"placa\":\"ABC12D\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-01-09\"}}]}";
        String respuesta = enviar(post("/api/clientes"), admin, cuerpo).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    // CD-28: con la app desde el 1-sep y hoy 12-nov, cargos del 9-sep, 9-oct y 9-nov y saldo $75.000. El OPERATOR
    // también lee la cuenta, y abrirla otra vez no suma cargos.
    @Test
    void laCuentaGeneraLosCargosDesdeLaFechaDeInicio() throws Exception {
        long cliente = clienteMensualDelDia9();
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value("2026-09-01"));

        for (String token : List.of(admin, operador, operador)) {
            enviar(get("/api/clientes/{id}/cuenta", cliente), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cuentaDesde").value("2026-09-01"))
                    .andExpect(jsonPath("$.saldo").value(75000))
                    .andExpect(jsonPath("$.cargos", hasSize(3)))
                    .andExpect(jsonPath("$.cargos[0].fecha").value("2026-11-09"))
                    .andExpect(jsonPath("$.cargos[0].valor").value(25000))
                    .andExpect(jsonPath("$.cargos[0].placa").value("ABC12D"))
                    .andExpect(jsonPath("$.cargos[0].descripcion").value("AKT negra"))
                    .andExpect(jsonPath("$.cargos[2].fecha").value("2026-09-09"));
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO", Integer.class)).isEqualTo(3);
    }

    // CD-29: sin la fecha de inicio no hay cargos, el saldo es $0 y la cuenta dice que falta.
    @Test
    void sinFechaDeInicioNoHayCargos() throws Exception {
        long cliente = clienteMensualDelDia9();

        enviar(get("/api/clientes/{id}/cuenta", cliente), operador)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value(nullValue()))
                .andExpect(jsonPath("$.saldo").value(0))
                .andExpect(jsonPath("$.cargos", hasSize(0)));
    }

    // CD-30: la moto se da de baja el 9-oct y la app se abre el 12-nov: cargos del 9-sep y 9-oct, saldo $50.000.
    @Test
    void elCicloDelDiaDeLaBajaSeCobraYLosSiguientesNo() throws Exception {
        reloj.fijar("2026-10-09T10:00:00");
        String cuerpo = "{\"alias\":\"Hermanos Ruiz\",\"motos\":[{\"placa\":\"\",\"descripcion\":\"AKT negra\","
                + "\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-09-09\"}}]}";
        String respuesta = enviar(post("/api/clientes"), admin, cuerpo).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long cliente = json.readTree(respuesta).get("id").asLong();
        long moto = json.readTree(respuesta).get("motos").get(0).get("id").asLong();
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-09-09\"}").andExpect(status().isOk());
        enviar(post("/api/motos/{id}/baja", moto), admin).andExpect(status().isOk());

        reloj.fijar("2026-11-12T10:00:00");
        enviar(get("/api/clientes/{id}/cuenta", cliente), admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargos", hasSize(2)))
                .andExpect(jsonPath("$.cargos[0].fecha").value("2026-10-09"))
                .andExpect(jsonPath("$.saldo").value(50000));
    }

    // RN-10: mover la fecha de inicio no borra los cargos que ya se generaron.
    @Test
    void moverLaFechaNoBorraLosCargosGenerados() throws Exception {
        long cliente = clienteMensualDelDia9();
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk());
        enviar(get("/api/clientes/{id}/cuenta", cliente), admin).andExpect(jsonPath("$.cargos", hasSize(3)));

        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-11-01\"}").andExpect(status().isOk());

        enviar(get("/api/clientes/{id}/cuenta", cliente), admin)
                .andExpect(jsonPath("$.cargos", hasSize(3)))
                .andExpect(jsonPath("$.saldo").value(75000));
    }

    // D58(9), D50(5): el OPERATOR lee la cuenta pero no pone la fecha de inicio. La lee, como en el cuaderno, para que
    // el alta sepa si mostrar «Primer pago» (D64(4)).
    @Test
    void elOperatorLeeLaFechaDeInicioPeroNoLaPone() throws Exception {
        enviar(put("/api/negocio/cuenta-desde"), operador, INICIO).andExpect(status().isForbidden());
        enviar(get("/api/negocio/cuenta-desde"), operador).andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value(nullValue()));
        enviar(get("/api/negocio/cuenta-desde"), admin).andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").value(nullValue()));
        mvc.perform(get("/api/clientes/1/cuenta")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/negocio/cuenta-desde").contentType(MediaType.APPLICATION_JSON).content(INICIO))
                .andExpect(status().isUnauthorized());
    }

    // RNF-16, D55: antes de 2025 o sin fecha, 400 con el campo; el mensaje es el aprobado.
    @Test
    void laFechaDeInicioNoPuedeSerAnteriorA2025NiFaltar() throws Exception {
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2024-12-31\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cuentaDesde").value("La fecha no puede ser antes del 1 ene 2025."));
        enviar(put("/api/negocio/cuenta-desde"), admin, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cuentaDesde").exists());
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2025-01-01\"}").andExpect(status().isOk());
    }

    @Test
    void unClienteQueNoExisteDa404() throws Exception {
        enviar(get("/api/clientes/{id}/cuenta", 987654), admin).andExpect(status().isNotFound());
    }

    // CS-11: la fecha de inicio no sale en la ruta pública del negocio.
    @Test
    void laRutaPublicaDelNegocioNoTraeLaFecha() throws Exception {
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk());

        mvc.perform(get("/api/public/negocio")).andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaDesde").doesNotExist());
    }

    // CA7: dos aperturas a la vez de la misma cuenta no duplican cargos ni fallan.
    @Test
    void dosAperturasALaVezNoDuplicanNiFallan() throws Exception {
        long cliente = clienteMensualDelDia9();
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk());

        int peticiones = 4;
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(peticiones);
        List<Future<Integer>> respuestas = new ArrayList<>();
        for (int i = 0; i < peticiones; i++) {
            Callable<Integer> abrir = () -> {
                salida.await();
                return enviar(get("/api/clientes/{id}/cuenta", cliente), operador).andReturn().getResponse().getStatus();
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

    private static String plan(String tipo, String desde) {
        return "{\"tipo\":\"" + tipo + "\",\"desde\":\"" + desde + "\"}";
    }

    private long idPlanVigente(long cliente) throws Exception {
        String cuerpo = enviar(get("/api/clientes/{id}", cliente), admin).andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo).at("/motos/0/planVigente/id").asLong();
    }

    private long idMotoDe(long cliente) throws Exception {
        String cuerpo = enviar(get("/api/clientes/{id}", cliente), admin).andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo).at("/motos/0/id").asLong();
    }

    // CD-31: con el cargo del 9-nov sin anular, ni el plan ni el precio de la mensualidad se corrigen; no cambia nada.
    @Test
    void conCargosSinAnularNiElPlanNiElPrecioSeCorrigen() throws Exception {
        long cliente = clienteMensualDelDia9();
        long moto = idMotoDe(cliente);
        long delAlta = idPlanVigente(cliente);
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk());
        enviar(get("/api/clientes/{id}/cuenta", cliente), admin).andExpect(jsonPath("$.cargos", hasSize(3)));

        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, plan("MENSUAL", "2026-01-10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya tiene mensualidades anotadas: el plan no se corrige."));
        assertThat(idPlanVigente(cliente)).isEqualTo(delAlta);

        long precio = jdbc.queryForObject("SELECT ID_PRECIO FROM parqueadero.PRECIO WHERE CONCEPTO = 'MENSUALIDAD'", Long.class);
        enviar(post("/api/precios/{id}/correccion", precio), admin, "{\"valor\":30000}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Ya hay mensualidades anotadas con este precio: no se corrige. Ponga un precio nuevo."));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PRECIO WHERE FECHA_ANULACION IS NULL", Integer.class))
                .isEqualTo(1);
    }

    // CD-31, spec 04-anulaciones 4.2: con las tres mensualidades anuladas ya no hay cargos sin anular, y el precio y el
    // plan se corrigen.
    @Test
    void conLasMensualidadesAnuladasElPrecioYElPlanSeCorrigen() throws Exception {
        long cliente = clienteMensualDelDia9();
        long moto = idMotoDe(cliente);
        long delAlta = idPlanVigente(cliente);
        enviar(put("/api/negocio/cuenta-desde"), admin, INICIO).andExpect(status().isOk());
        String cuenta = enviar(get("/api/clientes/{id}/cuenta", cliente), admin).andReturn().getResponse()
                .getContentAsString();
        for (var cargo : json.readTree(cuenta).get("cargos")) {
            enviar(post("/api/clientes/{id}/cargos/{idCargo}/anulacion", cliente, cargo.get("id").asLong()), admin,
                    "{\"motivo\":\"Se anotó con el día equivocado\"}").andExpect(status().isOk());
        }

        long precio = jdbc.queryForObject("SELECT ID_PRECIO FROM parqueadero.PRECIO WHERE CONCEPTO = 'MENSUALIDAD'",
                Long.class);
        enviar(post("/api/precios/{id}/correccion", precio), admin, "{\"valor\":30000}").andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delAlta), admin, plan("MENSUAL", "2026-01-10"))
                .andExpect(status().isOk());
    }

    // CD-31: un precio programado y un plan futuro, sin cargos, se corrigen o se anulan.
    @Test
    void sinCargosElPlanFuturoYElPrecioProgramadoSeSiguenTocando() throws Exception {
        long cliente = clienteMensualDelDia9();
        long moto = idMotoDe(cliente);
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-01")).andExpect(status().isOk());
        String respuesta = enviar(get("/api/clientes/{id}", cliente), admin).andReturn().getResponse().getContentAsString();
        long delCambio = json.readTree(respuesta).at("/motos/0/cambiosProgramados/0/id").asLong();
        enviar(post("/api/motos/{id}/planes/{idPlan}/correccion", moto, delCambio), admin, plan("POR_DIAS", "2026-12-05"))
                .andExpect(status().isOk());

        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"valor\":30000,\"desde\":\"2027-01-01\"}")
                .andExpect(status().isOk());
        long programado = jdbc.queryForObject(
                "SELECT ID_PRECIO FROM parqueadero.PRECIO WHERE DESDE = DATE '2027-01-01'", Long.class);
        enviar(post("/api/precios/{id}/anulacion", programado), admin).andExpect(status().isOk());
    }

    // CD-33: con cargos del 9-oct y del 9-nov y hoy 20-nov, de mensual a mensual da 409 con el campo tipo; el plan,
    // los cargos y el saldo quedan como estaban. De por días a por días y de por días a mensual se aceptan; se compara
    // con el plan que rige en la fecha del cambio.
    @Test
    void deMensualAMensualDa409YLosDemasCambiosSeAceptan() throws Exception {
        reloj.fijar("2026-11-20T10:00:00");
        long cliente = clienteMensualDelDia9();
        long moto = idMotoDe(cliente);
        long delAlta = idPlanVigente(cliente);
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-10-01\"}").andExpect(status().isOk());
        enviar(get("/api/clientes/{id}/cuenta", cliente), admin).andExpect(jsonPath("$.saldo").value(50000));

        enviar(post("/api/motos/{id}/planes", moto), admin, plan("MENSUAL", "2026-11-20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La moto ya es mensual"))
                .andExpect(jsonPath("$.campos.tipo").value("La moto ya es mensual"));
        assertThat(idPlanVigente(cliente)).isEqualTo(delAlta);
        enviar(get("/api/clientes/{id}/cuenta", cliente), admin)
                .andExpect(jsonPath("$.cargos", hasSize(2)))
                .andExpect(jsonPath("$.cargos[0].fecha").value("2026-11-09"))
                .andExpect(jsonPath("$.cargos[1].fecha").value("2026-10-09"))
                .andExpect(jsonPath("$.saldo").value(50000));

        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-01")).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("POR_DIAS", "2026-12-10")).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("MENSUAL", "2026-12-20")).andExpect(status().isOk());
        enviar(post("/api/motos/{id}/planes", moto), admin, plan("MENSUAL", "2026-11-25"))
                .andExpect(status().isConflict());
    }
}

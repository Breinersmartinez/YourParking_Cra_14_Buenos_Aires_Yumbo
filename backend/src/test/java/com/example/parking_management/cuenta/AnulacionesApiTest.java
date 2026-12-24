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

import java.sql.Timestamp;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Anular mensualidades y pagos por la API (spec 04-anulaciones, 4.2 y 4.3; CA7), con datos de la base. «Hoy» es el
// 20-nov-2026 de Bogotá; el cliente paga el 9 desde el 9-sep y la app cuenta desde el 1-sep, así que debe 9-sep,
// 9-oct y 9-nov ($75.000). Datos ficticios.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class AnulacionesApiTest {

    @TestConfiguration
    static class RelojDeLaAnulacion {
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

    private User usuarioAdmin;
    private String admin;
    private String operador;
    private long cliente;
    private long marta;

    @BeforeEach
    void preparar() throws Exception {
        reloj.fijar("2026-11-20T10:00:00");
        usuarioAdmin = usuarios.crear(Role.ADMIN, true);
        admin = usuarios.token(usuarioAdmin);
        User usuarioOperador = usuarios.crear(Role.OPERATOR, true);
        operador = usuarios.token(usuarioOperador);
        nombrar(usuarioAdmin, "Andrés", "Castro");
        nombrar(usuarioOperador, "Luisa", "Gómez");
        enviar(post("/api/precios"), admin, "{\"concepto\":\"MENSUALIDAD\",\"valor\":25000,\"desde\":\"2026-01-01\"}")
                .andExpect(status().isOk());
        enviar(put("/api/negocio/cuenta-desde"), admin, "{\"cuentaDesde\":\"2026-09-01\"}").andExpect(status().isOk());
        cliente = clienteDelDia9("Hermanos Ruiz", "ABC12D");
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

    private void nombrar(User usuario, String nombre, String apellido) {
        jdbc.update("UPDATE parqueadero.USUARIO SET NOMBRE = ?, APELLIDO = ? WHERE CORREO = ?", nombre, apellido,
                usuario.getUsername());
    }

    private long clienteDelDia9(String alias, String placa) throws Exception {
        String alta = "{\"alias\":\"" + alias + "\",\"motos\":[{\"placa\":\"" + placa
                + "\",\"descripcion\":\"AKT negra\",\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-09-09\"}}]}";
        return id(enviar(post("/api/clientes"), admin, alta).andExpect(status().isCreated()));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        return mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo));
    }

    private long id(ResultActions respuesta) throws Exception {
        return json.readTree(respuesta.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private String cuenta(long idCliente) throws Exception {
        return mvc.perform(get("/api/clientes/" + idCliente + "/cuenta").header("Authorization", admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    // Los cargos van del más nuevo al más viejo: el 9-sep es el último.
    private long mensualidadDel9Sep(long idCliente) throws Exception {
        return json.readTree(cuenta(idCliente)).at("/cargos/2/id").asLong();
    }

    private long pagar(String token, int monto) throws Exception {
        String pago = "{\"monto\":" + monto + ",\"fecha\":\"2026-11-20\",\"metodo\":\"EFECTIVO\",\"idReceptor\":"
                + marta + "}";
        String respuesta = enviar(post("/api/clientes/" + cliente + "/pagos"), token, pago)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).at("/pagos/0/id").asLong();
    }

    private String rutaMensualidad(long idCliente, long idCargo) {
        return "/api/clientes/" + idCliente + "/cargos/" + idCargo + "/anulacion";
    }

    private String rutaPago(long idCliente, long idPago) {
        return "/api/clientes/" + idCliente + "/pagos/" + idPago + "/anulacion";
    }

    private static String motivo(String texto) {
        return "{\"motivo\":\"" + texto + "\"}";
    }

    // CD-08, RF-25, D61(2), D61(3): el OPERATOR registra a las 11:30 p. m. de Bogotá, que en UTC ya es el 21; la
    // cuenta muestra esa hora y su nombre. El ADMIN anula al otro día: las mensualidades vuelven a deber y el pago
    // queda en «Anulado» con quién, cuándo y por qué, y en la base con su correo.
    @Test
    void elAdminAnulaUnPagoYLasMensualidadesVuelvenADeber() throws Exception {
        reloj.fijar("2026-11-20T23:30:15");
        long pago = pagar(operador, 50000);
        enviar(get("/api/clientes/" + cliente + "/cuenta"), admin, "")
                .andExpect(jsonPath("$.saldo").value(25000))
                .andExpect(jsonPath("$.pagos[0].registradoPor").value("Luisa Gómez"))
                .andExpect(jsonPath("$.pagos[0].registradoEl").value("2026-11-20T23:30:15"));

        reloj.fijar("2026-11-21T08:05:40");
        enviar(post(rutaPago(cliente, pago)), admin, motivo("  Se anotó dos veces  ")).andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(75000))
                .andExpect(jsonPath("$.pagos", hasSize(0)))
                .andExpect(jsonPath("$.cargos[0].estado").value("DEBE"))
                .andExpect(jsonPath("$.cargos[2].estado").value("DEBE"))
                .andExpect(jsonPath("$.pagosAnulados", hasSize(1)))
                .andExpect(jsonPath("$.pagosAnulados[0].monto").value(50000))
                .andExpect(jsonPath("$.pagosAnulados[0].recibio").value("Marta"))
                .andExpect(jsonPath("$.pagosAnulados[0].registradoPor").value("Luisa Gómez"))
                .andExpect(jsonPath("$.pagosAnulados[0].anuladoPor").value("Andrés Castro"))
                .andExpect(jsonPath("$.pagosAnulados[0].anuladoEl").value("2026-11-21T08:05:40"))
                .andExpect(jsonPath("$.pagosAnulados[0].motivo").value("Se anotó dos veces"));

        Map<String, Object> fila = jdbc.queryForMap(
                "SELECT ANULADO_POR, FECHA_ANULACION, MOTIVO_ANULACION, FECHA_CREACION FROM parqueadero.PAGO");
        assertThat(fila.get("ANULADO_POR")).isEqualTo(usuarioAdmin.getUsername());
        assertThat(fila.get("MOTIVO_ANULACION")).isEqualTo("Se anotó dos veces");
        assertThat(((Timestamp) fila.get("FECHA_ANULACION")).toLocalDateTime()).hasToString("2026-11-21T08:05:40");
        assertThat(((Timestamp) fila.get("FECHA_CREACION")).toLocalDateTime()).hasToString("2026-11-20T23:30:15");
    }

    // RF-08, D58(1), D61(1): con $25.000 pagados, anular el 9-sep pasa lo pagado al 9-oct; al abrir la cuenta otra
    // vez, el 9-sep no se vuelve a anotar.
    @Test
    void elAdminAnulaUnaMensualidadYLoPagadoPasaALaSiguiente() throws Exception {
        pagar(admin, 25000);
        long delNueveSep = mensualidadDel9Sep(cliente);

        enviar(post(rutaMensualidad(cliente, delNueveSep)), admin, motivo("La moto no vino en septiembre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(25000))
                .andExpect(jsonPath("$.cargos", hasSize(2)))
                .andExpect(jsonPath("$.cargos[1].fecha").value("2026-10-09"))
                .andExpect(jsonPath("$.cargos[1].estado").value("PAGADO"))
                .andExpect(jsonPath("$.cargos[0].estado").value("DEBE"))
                .andExpect(jsonPath("$.cargosAnulados", hasSize(1)))
                .andExpect(jsonPath("$.cargosAnulados[0].fecha").value("2026-09-09"))
                .andExpect(jsonPath("$.cargosAnulados[0].valor").value(25000))
                .andExpect(jsonPath("$.cargosAnulados[0].placa").value("ABC12D"))
                .andExpect(jsonPath("$.cargosAnulados[0].anuladoPor").value("Andrés Castro"))
                .andExpect(jsonPath("$.cargosAnulados[0].anuladoEl").value("2026-11-20T10:00:00"))
                .andExpect(jsonPath("$.cargosAnulados[0].motivo").value("La moto no vino en septiembre"));

        assertThat(json.readTree(cuenta(cliente)).get("cargos")).hasSize(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO", Integer.class)).isEqualTo(3);
    }

    // D58(9): el OPERATOR no tiene ELIMINAR en CARGOS ni en PAGOS; nada cambia.
    @Test
    void elOperatorNoAnula() throws Exception {
        long pago = pagar(admin, 25000);
        enviar(post(rutaMensualidad(cliente, mensualidadDel9Sep(cliente))), operador, motivo("Prueba"))
                .andExpect(status().isForbidden());
        enviar(post(rutaPago(cliente, pago)), operador, motivo("Prueba")).andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO WHERE FECHA_ANULACION IS NOT NULL",
                Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.PAGO WHERE FECHA_ANULACION IS NOT NULL",
                Integer.class)).isZero();
    }

    @Test
    void elMotivoFaltaOEsLargoDa400() throws Exception {
        String ruta = rutaMensualidad(cliente, mensualidadDel9Sep(cliente));
        for (String cuerpo : new String[]{"{}", motivo("   ")}) {
            enviar(post(ruta), admin, cuerpo).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.motivo").value("Escriba el motivo."));
        }
        enviar(post(ruta), admin, motivo("x".repeat(201))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.motivo").value("El motivo va hasta 200 letras."));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM parqueadero.CARGO WHERE FECHA_ANULACION IS NOT NULL",
                Integer.class)).isZero();

        enviar(post(ruta), admin, motivo(" " + "x".repeat(200) + " ")).andExpect(status().isOk());
    }

    // Lo de otro cliente no existe para este (spec 4.3).
    @Test
    void loQueNoExisteOEsDeOtroClienteDa404() throws Exception {
        long pago = pagar(admin, 25000);
        long delNueveSep = mensualidadDel9Sep(cliente);
        long otro = clienteDelDia9("Familia Mora", "XYZ98K");

        enviar(post(rutaMensualidad(999999, delNueveSep)), admin, motivo("Prueba")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese cliente."));
        enviar(post(rutaMensualidad(cliente, 999999)), admin, motivo("Prueba")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe esa mensualidad."));
        enviar(post(rutaMensualidad(otro, delNueveSep)), admin, motivo("Prueba")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe esa mensualidad."));
        enviar(post(rutaPago(cliente, 999999)), admin, motivo("Prueba")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese pago."));
        enviar(post(rutaPago(otro, pago)), admin, motivo("Prueba")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe ese pago."));
    }

    // RN-10: lo anulado no se anula otra vez; el motivo y la fecha de la primera vez se quedan.
    @Test
    void anularDosVecesDa409() throws Exception {
        long pago = pagar(admin, 25000);
        long delNueveSep = mensualidadDel9Sep(cliente);
        enviar(post(rutaMensualidad(cliente, delNueveSep)), admin, motivo("Primera")).andExpect(status().isOk());
        enviar(post(rutaPago(cliente, pago)), admin, motivo("Primera")).andExpect(status().isOk());

        enviar(post(rutaMensualidad(cliente, delNueveSep)), admin, motivo("Segunda")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya está anulado."));
        enviar(post(rutaPago(cliente, pago)), admin, motivo("Segunda")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya está anulado."));
        assertThat(jdbc.queryForObject("SELECT MOTIVO_ANULACION FROM parqueadero.PAGO", String.class))
                .isEqualTo("Primera");
    }

    // D61(5): en un cliente de baja también se anula; la moto de baja sigue con su placa en «Anulado».
    @Test
    void enUnClienteDeBajaTambienSeAnula() throws Exception {
        long pago = pagar(admin, 25000);
        long delNueveSep = mensualidadDel9Sep(cliente);
        enviar(post("/api/clientes/" + cliente + "/baja"), admin, "").andExpect(status().isOk());

        enviar(post(rutaPago(cliente, pago)), admin, motivo("Se anotó dos veces")).andExpect(status().isOk());
        enviar(post(rutaMensualidad(cliente, delNueveSep)), admin, motivo("No vino")).andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(50000))
                .andExpect(jsonPath("$.cargosAnulados[0].placa").value("ABC12D"));
    }
}

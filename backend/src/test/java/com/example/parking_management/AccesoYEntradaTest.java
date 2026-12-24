package com.example.parking_management;

import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Login, token y validación de entrada de I1 (spec 01-acceso-seguridad, 4.1 y 4.6; RF-32, RNF-11, RNF-16).
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class AccesoYEntradaTest {

    private static final String INYECCION = "' OR '1'='1' --";

    // Los únicos GET sin token: los datos del negocio (RF-37) y las tarifas de hoy (RF-35, CS-09).
    private static final List<String> PUBLICAS = List.of("/api/public/negocio", "/api/public/tarifas");

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired UserRepository userRepository;
    @Autowired JdbcTemplate jdbc;
    @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping rutas;

    // La base H2 se comparte entre las pruebas y la de clientes espera encontrarla sin ninguno.
    @AfterEach
    void borrarClientes() {
        jdbc.update("DELETE FROM parqueadero.PLAN_MOTO");
        jdbc.update("DELETE FROM parqueadero.MOTO");
        jdbc.update("DELETE FROM parqueadero.CLIENTE");
    }

    private String login(String email, String clave) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + clave + "\"}";
    }

    // CA4: sin token, cada ruta de la API responde 401, salvo el login y la lectura pública del negocio (CS-11).
    // Las rutas se leen de Spring, así que una ruta nueva entra sola en la prueba. Las excepciones van por ruta y
    // método exactos, nunca por prefijo: una ruta pública nueva hace fallar la prueba y hay que justificarla aquí.
    @Test
    void sinTokenCadaRutaDeLaApiResponde401() throws Exception {
        List<String> probadas = new ArrayList<>();
        List<String> sin401 = new ArrayList<>();
        for (RequestMappingInfo info : rutas.getHandlerMethods().keySet()) {
            for (String patron : info.getPathPatternsCondition().getPatternValues()) {
                if (!patron.startsWith("/api/") || patron.equals("/api/auth/login")) continue;
                String ruta = patron.replaceAll("\\{[^}]+}", "1");
                for (RequestMethod metodo : info.getMethodsCondition().getMethods()) {
                    if (metodo == RequestMethod.GET && PUBLICAS.contains(patron)) continue;
                    int codigo = mvc.perform(request(HttpMethod.valueOf(metodo.name()), ruta))
                            .andReturn().getResponse().getStatus();
                    probadas.add(metodo + " " + patron);
                    if (codigo != 401) sin401.add(metodo + " " + patron + " -> " + codigo);
                }
            }
        }
        assertThat(probadas).hasSizeGreaterThanOrEqualTo(40)
                .contains("POST /api/auth/register", "PUT /api/negocio",
                        "GET /api/clientes", "POST /api/clientes", "POST /api/clientes/{idCliente}/motos",
                        "POST /api/motos/{id}/planes", "POST /api/motos/{id}/planes/{idPlan}/anulacion",
                        "POST /api/motos/{id}/planes/{idPlan}/correccion",
                        "POST /api/motos/{id}/baja", "POST /api/clientes/{id}/baja",
                        "GET /api/precios", "POST /api/precios", "POST /api/precios/{id}/anulacion",
                        "POST /api/precios/{id}/correccion", "GET /api/motos/{id}/precios",
                        "POST /api/motos/{id}/precios", "POST /api/motos/{id}/precios/{idPrecio}/anulacion",
                        "POST /api/motos/{id}/precios/{idPrecio}/correccion",
                        "GET /api/clientes/{id}/cuenta", "POST /api/clientes/{id}/pagos",
                        "POST /api/clientes/{id}/cargos/{idCargo}/anulacion",
                        "POST /api/clientes/{id}/pagos/{idPago}/anulacion",
                        "GET /api/cuaderno", "GET /api/pagos/recaudado",
                        "GET /api/negocio/cuenta-desde",
                        "PUT /api/negocio/cuenta-desde",
                        "GET /api/negocio/umbral-atraso", "PUT /api/negocio/umbral-atraso",
                        "GET /api/receptores", "POST /api/receptores", "PUT /api/receptores/{id}",
                        "POST /api/receptores/{id}/desactivacion", "POST /api/receptores/{id}/activacion",
                        "GET /api/canales", "POST /api/canales", "PUT /api/canales/{id}",
                        "POST /api/canales/{id}/desactivacion", "POST /api/canales/{id}/activacion");
        assertThat(sin401).isEmpty();
    }

    @Test
    void loginCorrectoEntregaToken() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(admin.getEmail(), UsuariosDePrueba.CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    // RNF-11: clave incorrecta, usuario desactivado y token vencido.
    @Test
    void claveIncorrectaResponde401() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(admin.getEmail(), "otra-clave-123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));
    }

    @Test
    void usuarioDesactivadoNoEntraNiConTokenVigente() throws Exception {
        User inactivo = usuarios.crear(Role.ADMIN, false);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(inactivo.getEmail(), UsuariosDePrueba.CLAVE)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));
        mvc.perform(get("/api/users/me").header("Authorization", usuarios.token(inactivo)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenVencidoResponde401() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(get("/api/users/me").header("Authorization", usuarios.tokenVencido(admin)))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header("Authorization", usuarios.token(admin)))
                .andExpect(status().isOk());
    }

    // Hallazgo de BSM-06: un token viejo en el navegador no debe impedir volver a entrar.
    @Test
    void tokenDeOtraLlaveNoEstorbaElLogin() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", usuarios.tokenDeOtraLlave(admin))
                        .content(login(admin.getEmail(), UsuariosDePrueba.CLAVE)))
                .andExpect(status().isOk());
    }

    // CS-05: la app no autentica por cookie. El origen es el del frontend, que es otro que el de la API y está
    // permitido; un origen fuera de la lista lo corta antes el CORS con 403 (CS-04).
    @Test
    void cookieSinAuthorizationResponde401() throws Exception {
        mvc.perform(post("/api/precios").contentType(MediaType.APPLICATION_JSON)
                        .header("Cookie", "JSESSIONID=ABCDEF0123456789")
                        .header("Origin", "http://localhost:4200")
                        .content("{\"concepto\":\"MENSUALIDAD\",\"valor\":25000,\"desde\":\"2026-12-01\"}"))
                .andExpect(status().isUnauthorized());
    }

    // CS-06: el texto de inyección no abre sesión, no trae filas de más y se guarda tal cual.
    @Test
    void inyeccionSqlNoTieneEfecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(INYECCION, INYECCION)))
                .andExpect(status().isUnauthorized());

        User admin = usuarios.crear(Role.ADMIN, true);
        String token = usuarios.token(admin);
        String cliente = "{\"alias\":\"" + INYECCION + "\",\"motos\":[{\"plan\":{\"tipo\":\"MENSUAL\",\"desde\":\"2026-12-01\"}}]}";
        mvc.perform(post("/api/clientes").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(cliente))
                .andExpect(status().isCreated());
        assertThat(jdbc.queryForList("SELECT ALIAS FROM parqueadero.CLIENTE", String.class)).containsExactly(INYECCION);

        long antes = userRepository.count();
        String registro = "{\"idCard\":880001,\"identificationType\":\"CC\",\"firstName\":\"" + INYECCION.replace("'", "\\u0027")
                + "\",\"lastName\":\"Ficticia\",\"email\":\"inyeccion@ejemplo.test\",\"password\":\"clave-larga-1\",\"role\":\"OPERATOR\"}";
        mvc.perform(post("/api/auth/register").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isOk());
        assertThat(userRepository.count()).isEqualTo(antes + 1);
        assertThat(userRepository.findByEmail("inyeccion@ejemplo.test").orElseThrow().getFirstName()).isEqualTo(INYECCION);
    }

    // RNF-16: el DTO se valida y el error dice qué campo falló, sin traza.
    @Test
    void datosInvalidosResponden400ConElCampo() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(post("/api/auth/register").header("Authorization", usuarios.token(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idCard\":880002,\"identificationType\":\"CC\",\"firstName\":\"Ana\","
                                + "\"lastName\":\"Ficticia\",\"email\":\"no-es-correo\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.password").exists())
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void correoRepetidoResponde409() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(post("/api/auth/register").header("Authorization", usuarios.token(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idCard\":880003,\"identificationType\":\"CC\",\"firstName\":\"Ana\","
                                + "\"lastName\":\"Ficticia\",\"email\":\"" + admin.getEmail() + "\",\"password\":\"clave-larga-1\",\"role\":\"OPERATOR\"}"))
                .andExpect(status().isConflict());
    }
}

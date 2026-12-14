package com.example.parking_management;

import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.model.user.User;
import com.example.parking_management.model.user.enums.Role;
import com.example.parking_management.repository.NegocioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Configuración del negocio por la API: lectura pública y edición del ADMIN (spec 02-configuracion-negocio, 4.2;
// RF-37, CS-11, D50(5)). Datos ficticios, que no se parecen a los reales.
@SpringBootTest
@AutoConfigureMockMvc
@Import(UsuariosDePrueba.class)
class NegocioApiTest {

    private static final String NOMBRE_INICIAL = "YourParking_Cra_14_Buenos_Aires_Yumbo";
    private static final String DATOS = "{\"nombre\":\"Parqueadero de prueba\",\"whatsapp\":\"3105550142\","
            + "\"direccion\":\"Diagonal 23 # 7-45, Los Almendros\"}";

    @Autowired MockMvc mvc;
    @Autowired UsuariosDePrueba usuarios;
    @Autowired NegocioRepository negocioRepository;
    @Autowired JdbcTemplate jdbc;

    private static String cuerpo(String nombre, String whatsapp, String direccion) {
        return "{\"nombre\":\"" + nombre + "\",\"whatsapp\":\"" + whatsapp + "\",\"direccion\":\"" + direccion + "\"}";
    }

    // La base H2 se comparte entre las pruebas: la fila vuelve a como la deja V2, auditoría incluida.
    @AfterEach
    void devolverLaFila() {
        jdbc.update("UPDATE parqueadero.NEGOCIO SET NOMBRE = ?, WHATSAPP = NULL, DIRECCION = NULL, CREADO_POR = NULL,"
                + " FECHA_CREACION = NULL, ULTIMA_MODIFICACION_POR = NULL, ULTIMA_MODIFICACION_DATE = NULL WHERE ID = 1",
                NOMBRE_INICIAL);
    }

    // CS-11: sin token responde 200 solo con nombre, WhatsApp y dirección.
    @Test
    void laLecturaEsPublicaYSoloTraeLosTresDatos() throws Exception {
        mvc.perform(get("/api/public/negocio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.*", hasSize(3)))
                .andExpect(jsonPath("$.nombre").value(NOMBRE_INICIAL))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andExpect(jsonPath("$.direccion").value(nullValue()));
    }

    // Spec de I1, 4.1: en una ruta pública un token que no sirve se descarta y la lectura sigue.
    @Test
    void unTokenQueNoSirveNoTapaLaLectura() throws Exception {
        User admin = usuarios.crear(Role.ADMIN, true);
        mvc.perform(get("/api/public/negocio").header("Authorization", usuarios.tokenVencido(admin)))
                .andExpect(status().isOk());
    }

    // RNF-15: la página pública lee desde un origen de CORS_ORIGENES (en las pruebas, el del frontend local);
    // otro origen no recibe Access-Control-Allow-Origin, como las vistas previas de Vercel (D48(3)).
    @Test
    void laLecturaPublicaSigueElCors() throws Exception {
        mvc.perform(get("/api/public/negocio").header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(get("/api/public/negocio").header("Origin", "https://otro-origen.test"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // CS-11 y D50(5): editar pide sesión y el permiso de configuración, que el OPERATOR no tiene.
    @Test
    void soloElAdminEdita() throws Exception {
        String operador = usuarios.token(usuarios.crear(Role.OPERATOR, true));
        User admin = usuarios.crear(Role.ADMIN, true);

        mvc.perform(put("/api/negocio").contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/negocio").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/negocio").header("Authorization", operador)
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/negocio").header("Authorization", usuarios.token(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isOk());

        mvc.perform(get("/api/public/negocio"))
                .andExpect(jsonPath("$.nombre").value("Parqueadero de prueba"))
                .andExpect(jsonPath("$.whatsapp").value("3105550142"))
                .andExpect(jsonPath("$.direccion").value("Diagonal 23 # 7-45, Los Almendros"));
        // Auditable guarda quién hizo el último cambio.
        assertThat(negocioRepository.findById(Negocio.ID_UNICO).orElseThrow().getLastModifiedBy())
                .isEqualTo(admin.getUsername());
        assertThat(negocioRepository.count()).isEqualTo(1);
    }

    // CS-11: la ruta pública no acepta escrituras.
    @Test
    void laRutaPublicaNoAceptaEscrituras() throws Exception {
        mvc.perform(post("/api/public/negocio").contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/public/negocio").contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/public/negocio"))
                .andExpect(status().isUnauthorized());
    }

    // CA7: cada dato mal escrito da 400 con su campo.
    @Test
    void losDatosMalEscritosDan400ConElCampo() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        String[][] casos = {
                {cuerpo("Parqueadero", "+573105550142", ""), "whatsapp"},
                {cuerpo("Parqueadero", "310 555 0142", ""), "whatsapp"},
                {cuerpo("Parqueadero", "3105550", ""), "whatsapp"},
                {cuerpo("Parqueadero", "1105550142", ""), "whatsapp"},
                {cuerpo("", "3105550142", ""), "nombre"},
                {cuerpo("x".repeat(81), "3105550142", ""), "nombre"},
                {cuerpo("Parqueadero", "3105550142", "x".repeat(161)), "direccion"},
        };
        for (String[] caso : casos) {
            mvc.perform(put("/api/negocio").header("Authorization", admin)
                            .contentType(MediaType.APPLICATION_JSON).content(caso[0]))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.*", hasSize(1)))
                    .andExpect(jsonPath("$.campos." + caso[1]).exists());
        }
    }

    // Spec 4.2 y caso borde de 5: vacío borra el dato y queda null; los espacios de los extremos se quitan.
    @Test
    void vacioBorraElDato() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        mvc.perform(put("/api/negocio").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("  Parqueadero de prueba  ", "", "   ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Parqueadero de prueba"))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andExpect(jsonPath("$.direccion").value(nullValue()));
    }

    // Caso borde de 5: el texto se guarda tal cual, sin interpretarlo.
    @Test
    void elTextoSeGuardaTalCual() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        String direccion = "Diagonal 23 # 7-45 <script>alert(1)</script> ' OR '1'='1";
        mvc.perform(put("/api/negocio").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("Parqueadero", "", direccion)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/public/negocio"))
                .andExpect(jsonPath("$.direccion").value(direccion));
        assertThat(negocioRepository.count()).isEqualTo(1);
    }

    // La respuesta no expone la auditoría ni otros campos de la entidad.
    @Test
    void laRespuestaDelPutTraeLosMismosTresDatos() throws Exception {
        String admin = usuarios.token(usuarios.crear(Role.ADMIN, true));
        mvc.perform(put("/api/negocio").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(jsonPath("$.*", hasSize(3)));
    }
}

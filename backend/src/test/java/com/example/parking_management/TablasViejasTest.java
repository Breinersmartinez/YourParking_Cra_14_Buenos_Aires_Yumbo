package com.example.parking_management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// V5 quita VEHICULO, TARIFA y ABONO y deja las tablas que usa la app (spec 03-quitar-tablas-viejas, CA5, D53(1)).
// Si una migración nueva las vuelve a crear, esta prueba lo avisa.
@SpringBootTest
class TablasViejasTest {

    @Autowired JdbcTemplate jdbc;

    private List<String> tablas() {
        return jdbc.queryForList(
                "SELECT upper(table_name) FROM information_schema.tables WHERE table_schema = 'parqueadero'", String.class);
    }

    @Test
    void lasTablasDelSistemaGenericoYaNoExisten() {
        assertThat(tablas()).doesNotContain("VEHICULO", "TARIFA", "ABONO");
    }

    @Test
    void lasTablasDeLaAppSiguen() {
        assertThat(tablas()).contains("USUARIO", "NEGOCIO", "CLIENTE", "MOTO", "PLAN_MOTO", "PRECIO", "PRECIO_PROPIO");
    }
}

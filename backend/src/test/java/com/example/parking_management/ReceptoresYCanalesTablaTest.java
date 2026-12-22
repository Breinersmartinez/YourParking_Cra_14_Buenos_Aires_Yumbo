package com.example.parking_management;

import com.example.parking_management.model.receptor.Receptor;
import com.example.parking_management.repository.ReceptorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Las tablas de V7 guardan lo que pide la spec 04-receptores-y-canales, 4.1 (CA6). Cada prueba se deshace al terminar,
// porque la base H2 se comparte entre clases de prueba.
@SpringBootTest
@Transactional
class ReceptoresYCanalesTablaTest {

    @Autowired ReceptorRepository receptores;
    @Autowired JdbcTemplate jdbc;

    @Test
    void unaPersonaSeGuardaActivaConSuAuditoria() {
        Receptor marta = new Receptor();
        marta.setNombre("Marta");
        receptores.saveAndFlush(marta);

        Map<String, Object> fila = jdbc.queryForMap(
                "SELECT NOMBRE, ACTIVO, FECHA_CREACION FROM parqueadero.RECEPTOR WHERE ID_RECEPTOR = ?", marta.getId());
        assertThat(fila.get("NOMBRE")).isEqualTo("Marta");
        assertThat(fila.get("ACTIVO")).isEqualTo(true);
        assertThat(fila.get("FECHA_CREACION")).isNotNull();
    }

    @Test
    void laBaseRechazaElNombreVacioODe41Letras() {
        for (String insertar : List.of("INSERT INTO parqueadero.RECEPTOR (NOMBRE) VALUES (?)",
                "INSERT INTO parqueadero.CANAL_TRANSFERENCIA (NOMBRE) VALUES (?)")) {
            assertThatThrownBy(() -> jdbc.update(insertar, (Object) null))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> jdbc.update(insertar, "x".repeat(41)))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(jdbc.update(insertar, "x".repeat(40))).isEqualTo(1);
        }
    }

    // D59(1): la app empieza con los dos canales que nombra RF-28, activos.
    @Test
    void nequiYBancolombiaVienenSembradosYActivos() {
        assertThat(jdbc.queryForList(
                "SELECT NOMBRE FROM parqueadero.CANAL_TRANSFERENCIA WHERE ACTIVO ORDER BY ID_CANAL", String.class))
                .containsExactly("Nequi", "Bancolombia");
    }
}

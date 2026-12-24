package com.example.parking_management;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// La tabla de V8 guarda lo que pide la spec 04-pagos, 4.1 (CA7): la base rechaza un monto fuera del tope, el canal en
// un pago en efectivo y el pago sin quien recibió. Cada prueba se deshace al terminar, porque la base H2 se comparte.
@SpringBootTest
@Transactional
class PagoTablaTest {

    private static final String INSERTAR = "INSERT INTO parqueadero.PAGO (ID_CLIENTE, FECHA, MONTO, METODO, ID_CANAL,"
            + " ID_RECEPTOR) VALUES (?, DATE '2026-11-20', ?, ?, ?, ?)";

    @Autowired JdbcTemplate jdbc;

    private Long cliente;
    private Long receptor;
    private Long nequi;

    @BeforeEach
    void datos() {
        jdbc.update("INSERT INTO parqueadero.CLIENTE (ALIAS) VALUES ('Hermanos Ruiz')");
        cliente = jdbc.queryForObject("SELECT MAX(ID_CLIENTE) FROM parqueadero.CLIENTE", Long.class);
        jdbc.update("INSERT INTO parqueadero.RECEPTOR (NOMBRE) VALUES ('Marta')");
        receptor = jdbc.queryForObject("SELECT MAX(ID_RECEPTOR) FROM parqueadero.RECEPTOR", Long.class);
        nequi = jdbc.queryForObject("SELECT ID_CANAL FROM parqueadero.CANAL_TRANSFERENCIA WHERE NOMBRE = 'Nequi'", Long.class);
    }

    @Test
    void unPagoEnEfectivoYUnaTransferenciaConCanalSeGuardan() {
        assertThat(jdbc.update(INSERTAR, cliente, 25000, "EFECTIVO", null, receptor)).isEqualTo(1);
        assertThat(jdbc.update(INSERTAR, cliente, 1000000, "TRANSFERENCIA", nequi, receptor)).isEqualTo(1);
        assertThat(jdbc.update(INSERTAR, cliente, 1, "TRANSFERENCIA", null, receptor)).isEqualTo(1);
    }

    @Test
    void laBaseRechazaElMontoFueraDelTope() {
        assertThatThrownBy(() -> jdbc.update(INSERTAR, cliente, 0, "EFECTIVO", null, receptor))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(INSERTAR, cliente, 1000001, "EFECTIVO", null, receptor))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // D58(10): el canal solo va en una transferencia.
    @Test
    void laBaseRechazaElCanalEnUnPagoEnEfectivo() {
        assertThatThrownBy(() -> jdbc.update(INSERTAR, cliente, 25000, "EFECTIVO", nequi, receptor))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // RF-27, D58(10): quién recibió el dinero es obligatorio.
    @Test
    void laBaseRechazaElPagoSinQuienRecibio() {
        assertThatThrownBy(() -> jdbc.update(INSERTAR, cliente, 25000, "EFECTIVO", null, null))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

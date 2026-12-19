package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.model.cliente.Cliente;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.repository.ClienteRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Las tablas de V4 guardan lo que piden la spec 03-precios-tarifas, 4.1, y D57(2). Cada prueba se deshace al
// terminar, porque la base H2 se comparte entre clases de prueba.
@SpringBootTest
@Transactional
class PreciosTablaTest {

    @Autowired PrecioJpaRepository precios;
    @Autowired PrecioPropioJpaRepository propios;
    @Autowired ClienteRepository clienteRepository;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;

    private Long moto() {
        Cliente cliente = new Cliente();
        cliente.setAlias("Doña Remedios");
        Moto moto = new Moto();
        moto.setCliente(cliente);
        cliente.getMotos().add(moto);
        clienteRepository.saveAndFlush(cliente);
        return moto.getId();
    }

    private PrecioJpa precio(Concepto concepto, String valor, String desde) {
        PrecioJpa p = new PrecioJpa();
        p.setConcepto(concepto);
        p.setValor(new BigDecimal(valor));
        p.setDesde(LocalDate.parse(desde));
        return p;
    }

    @Test
    void unPrecioSeGuardaYSeLeeConSuConceptoYSuFecha() {
        Long id = precios.saveAndFlush(precio(Concepto.MENSUALIDAD, "25000", "2026-01-01")).getId();
        em.clear();

        PrecioJpa leido = precios.findById(id).orElseThrow();
        assertThat(leido.getConcepto()).isEqualTo(Concepto.MENSUALIDAD);
        assertThat(leido.getValor()).isEqualByComparingTo("25000");
        assertThat(leido.getDesde()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(leido.getFechaAnulacion()).isNull();
        assertThat(precios.findByConcepto(Concepto.VISITA_DIA)).isEmpty();
    }

    @Test
    void laBaseRechazaUnConceptoFueraDeLaLista() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO (CONCEPTO, VALOR, DESDE) VALUES ('ANUAL', 25000, DATE '2026-01-01')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // D57(5): el tope también lo guarda la base, no solo la API.
    @Test
    void laBaseRechazaUnValorDeCeroOMayorAlTope() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO (CONCEPTO, VALOR, DESDE) VALUES ('MENSUALIDAD', 0, DATE '2026-01-01')"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO (CONCEPTO, VALOR, DESDE) VALUES ('MENSUALIDAD', 1000001, DATE '2026-01-01')"))
                .isInstanceOf(DataIntegrityViolationException.class);
        jdbc.update("INSERT INTO parqueadero.PRECIO (CONCEPTO, VALOR, DESDE) VALUES ('MENSUALIDAD', 1000000, DATE '2026-01-01')");
    }

    // D57(2): la anulación lleva la fecha y quién la hizo, las dos o ninguna.
    @Test
    void laBaseRechazaUnaAnulacionAMedias() {
        Long id = precios.saveAndFlush(precio(Concepto.DIA_CLIENTE, "6000", "2025-03-05")).getId();

        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.PRECIO SET FECHA_ANULACION = TIMESTAMP '2026-12-17 10:00:00' WHERE ID_PRECIO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.PRECIO SET ANULADO_POR = 'admin@ejemplo.test' WHERE ID_PRECIO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // D53(3): la fecha de un precio anulado se vuelve a usar y la fila anulada se conserva.
    @Test
    void laFechaDeUnPrecioAnuladoSeVuelveAUsar() {
        Long id = precios.saveAndFlush(precio(Concepto.VISITA_NOCHE, "3000", "2027-01-01")).getId();
        jdbc.update("UPDATE parqueadero.PRECIO SET FECHA_ANULACION = TIMESTAMP '2026-12-17 10:00:00', ANULADO_POR = 'admin@ejemplo.test' WHERE ID_PRECIO = ?", id);
        precios.saveAndFlush(precio(Concepto.VISITA_NOCHE, "3500", "2027-01-01"));

        assertThat(precios.findByConcepto(Concepto.VISITA_NOCHE)).hasSize(2);
    }

    @Test
    void unPrecioPropioSinValorEsVolverALaEstandar() {
        Long idMoto = moto();
        PrecioPropioJpa vuelta = new PrecioPropioJpa();
        vuelta.setIdMoto(idMoto);
        vuelta.setDesde(LocalDate.of(2026, 12, 1));
        propios.saveAndFlush(vuelta);
        em.clear();

        assertThat(propios.findByIdMoto(idMoto)).singleElement().satisfies(p -> {
            assertThat(p.getValor()).isNull();
            assertThat(p.getDesde()).isEqualTo(LocalDate.of(2026, 12, 1));
        });
    }

    @Test
    void laBaseRechazaUnPrecioPropioDeUnaMotoInexistenteOConValorFueraDelTope() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO_PROPIO (ID_MOTO, VALOR, DESDE) VALUES (-1, 3000, DATE '2026-11-01')"))
                .isInstanceOf(DataIntegrityViolationException.class);
        Long idMoto = moto();
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO_PROPIO (ID_MOTO, VALOR, DESDE) VALUES (?, 0, DATE '2026-11-01')", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PRECIO_PROPIO (ID_MOTO, VALOR, DESDE) VALUES (?, 1000001, DATE '2026-11-01')", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void laAnulacionDelPrecioPropioTambienVaCompleta() {
        Long idMoto = moto();
        PrecioPropioJpa propio = new PrecioPropioJpa();
        propio.setIdMoto(idMoto);
        propio.setValor(new BigDecimal("3000"));
        propio.setDesde(LocalDate.of(2026, 11, 1));
        Long id = propios.saveAndFlush(propio).getId();

        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.PRECIO_PROPIO SET ANULADO_POR = 'admin@ejemplo.test' WHERE ID_PRECIO_PROPIO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

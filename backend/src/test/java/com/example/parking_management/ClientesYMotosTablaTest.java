package com.example.parking_management;

import com.example.parking_management.model.cliente.Cliente;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.model.moto.PlanMoto;
import com.example.parking_management.model.moto.TipoPlan;
import com.example.parking_management.repository.ClienteRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Las tablas de V3 guardan lo que piden la spec 03-clientes-motos, 4.1, y D53(14). Cada prueba se deshace al
// terminar, porque la base H2 se comparte entre clases de prueba.
@SpringBootTest
@Transactional
class ClientesYMotosTablaTest {

    @Autowired ClienteRepository clienteRepository;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;

    private Long motoConPlan() {
        Cliente cliente = new Cliente();
        cliente.setAlias("Don Arcadio");
        Moto moto = new Moto();
        moto.setCliente(cliente);
        moto.setPlaca("ABC12D");
        cliente.getMotos().add(moto);
        PlanMoto plan = new PlanMoto();
        plan.setMoto(moto);
        plan.setTipo(TipoPlan.MENSUAL);
        plan.setDesde(LocalDate.of(2026, 11, 20));
        moto.getPlanes().add(plan);
        clienteRepository.saveAndFlush(cliente);
        return moto.getId();
    }

    private int planes(Long idMoto) {
        return jdbc.queryForObject("SELECT count(*) FROM parqueadero.PLAN_MOTO WHERE ID_MOTO = ?", Integer.class, idMoto);
    }

    @Test
    void unClienteSeGuardaConSuMotoYSuPlan() {
        Long idMoto = motoConPlan();
        em.clear();
        Cliente leido = clienteRepository.findAll().stream()
                .filter(c -> c.getMotos().stream().anyMatch(m -> m.getId().equals(idMoto))).findFirst().orElseThrow();
        Moto moto = leido.getMotos().get(0);
        assertThat(moto.getPlaca()).isEqualTo("ABC12D");
        assertThat(moto.getPlanes()).singleElement().satisfies(p -> {
            assertThat(p.getTipo()).isEqualTo(TipoPlan.MENSUAL);
            assertThat(p.getDesde()).isEqualTo(LocalDate.of(2026, 11, 20));
            assertThat(p.getFechaAnulacion()).isNull();
        });
    }

    @Test
    void laBaseRechazaUnTipoDePlanFueraDeLaLista() {
        Long idMoto = motoConPlan();
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.PLAN_MOTO (ID_MOTO, TIPO, DESDE) VALUES (?, 'ANUAL', DATE '2027-01-05')", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // D53(14): la anulación lleva la fecha y quién la hizo, las dos o ninguna.
    @Test
    void laBaseRechazaUnaAnulacionAMedias() {
        Long idMoto = motoConPlan();
        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.PLAN_MOTO SET FECHA_ANULACION = TIMESTAMP '2026-12-14 10:00:00' WHERE ID_MOTO = ?", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.PLAN_MOTO SET ANULADO_POR = 'admin@ejemplo.test' WHERE ID_MOTO = ?", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void laBaseRechazaUnaMotoSinCliente() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.MOTO (ID_CLIENTE, PLACA) VALUES (-1, 'XYZ98')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // D53(14): la fecha de un cambio anulado se vuelve a programar y la fila anulada se conserva.
    @Test
    void laFechaDeUnCambioAnuladoSeVuelveAProgramar() {
        Long idMoto = motoConPlan();
        jdbc.update("INSERT INTO parqueadero.PLAN_MOTO (ID_MOTO, TIPO, DESDE) VALUES (?, 'POR_DIAS', DATE '2027-01-05')", idMoto);
        jdbc.update("UPDATE parqueadero.PLAN_MOTO SET FECHA_ANULACION = TIMESTAMP '2026-12-14 10:00:00', ANULADO_POR = 'admin@ejemplo.test' "
                + "WHERE ID_MOTO = ? AND DESDE = DATE '2027-01-05'", idMoto);
        jdbc.update("INSERT INTO parqueadero.PLAN_MOTO (ID_MOTO, TIPO, DESDE) VALUES (?, 'MENSUAL', DATE '2027-01-05')", idMoto);
        assertThat(planes(idMoto)).isEqualTo(3);
    }
}

package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.model.cliente.Cliente;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.model.moto.PlanMoto;
import com.example.parking_management.model.moto.TipoPlan;
import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.repository.ClienteRepository;
import com.example.parking_management.repository.NegocioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

// La tabla de V6 guarda lo que pide la spec 04-cargos-y-saldo, 4.1, y el adaptador la traduce al dominio. Cada
// prueba se deshace al terminar, porque la base H2 se comparte entre clases de prueba.
@SpringBootTest
@Transactional
class CargosTablaTest {

    @Autowired CargoJpaRepository cargos;
    @Autowired RepositorioDeCargos repositorio;
    @Autowired ClienteRepository clienteRepository;
    @Autowired NegocioRepository negocio;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;

    private Cliente cliente;
    private Moto moto;

    private Long motoConPlanMensual(String desde) {
        cliente = new Cliente();
        cliente.setAlias("Hermanos Ruiz");
        moto = new Moto();
        moto.setCliente(cliente);
        PlanMoto plan = new PlanMoto();
        plan.setMoto(moto);
        plan.setTipo(TipoPlan.MENSUAL);
        plan.setDesde(LocalDate.parse(desde));
        moto.getPlanes().add(plan);
        cliente.getMotos().add(moto);
        clienteRepository.saveAndFlush(cliente);
        return moto.getId();
    }

    private CargoJpa cargo(Long idMoto, String fecha, String valor) {
        CargoJpa c = new CargoJpa();
        c.setIdMoto(idMoto);
        c.setTipo(TipoDeCargo.MENSUALIDAD);
        c.setFecha(LocalDate.parse(fecha));
        c.setValor(new BigDecimal(valor));
        return c;
    }

    // RNF-25: anular solo toca la fila sin anular; de dos anulaciones a la vez, la segunda no cambia nada y el caso de
    // uso responde 409.
    @Test
    void anularDosVecesSoloEscribeLaPrimera() {
        Long idCargo = cargos.saveAndFlush(cargo(motoConPlanMensual("2026-09-09"), "2026-09-09", "25000")).getId();
        LocalDateTime el = LocalDateTime.parse("2026-11-20T10:00:00");

        assertThat(cargos.anular(idCargo, el, "usuario1@ejemplo.test", "Primera")).isEqualTo(1);
        assertThat(cargos.anular(idCargo, el.plusMinutes(1), "usuario2@ejemplo.test", "Segunda")).isZero();
        assertThat(jdbc.queryForMap("SELECT ANULADO_POR, MOTIVO_ANULACION FROM parqueadero.CARGO WHERE ID_CARGO = ?",
                idCargo))
                .containsEntry("ANULADO_POR", "usuario1@ejemplo.test").containsEntry("MOTIVO_ANULACION", "Primera");
    }

    @Test
    void unCargoSeGuardaYSeLeeConSuFechaYSuValor() {
        Long idMoto = motoConPlanMensual("2026-09-09");
        repositorio.guardar(List.of(new CargoNuevo(idMoto, LocalDate.parse("2026-09-09"), new BigDecimal("25000"))));
        em.clear();

        List<Cargo> leidos = repositorio.cargosDelCliente(cliente.getId());
        assertThat(leidos).singleElement().satisfies(c -> {
            assertThat(c.idMoto()).isEqualTo(idMoto);
            assertThat(c.fecha()).isEqualTo(LocalDate.of(2026, 9, 9));
            assertThat(c.valor()).isEqualByComparingTo("25000");
            assertThat(c.anulado()).isFalse();
        });
    }

    // RNF-25, D58(1): la base no deja repetir (moto, tipo, fecha), tampoco cuando el primero está anulado.
    @Test
    void laBaseRechazaUnCargoRepetidoAunqueElPrimeroEsteAnulado() {
        Long idMoto = motoConPlanMensual("2026-09-09");
        Long id = cargos.saveAndFlush(cargo(idMoto, "2026-09-09", "25000")).getId();
        jdbc.update("UPDATE parqueadero.CARGO SET FECHA_ANULACION = TIMESTAMP '2026-12-21 10:00:00', ANULADO_POR = 'admin@ejemplo.test', MOTIVO_ANULACION = 'No usó el mes' WHERE ID_CARGO = ?", id);

        assertThatThrownBy(() -> cargos.saveAndFlush(cargo(idMoto, "2026-09-09", "25000")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void laBaseRechazaUnTipoFueraDeLaListaYUnValorFueraDelTope() {
        Long idMoto = motoConPlanMensual("2026-09-09");

        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.CARGO (ID_MOTO, TIPO, FECHA, VALOR) VALUES (?, 'ANUAL', DATE '2026-09-09', 25000)", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.CARGO (ID_MOTO, TIPO, FECHA, VALOR) VALUES (?, 'MENSUALIDAD', DATE '2026-09-09', 0)", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.CARGO (ID_MOTO, TIPO, FECHA, VALOR) VALUES (?, 'MENSUALIDAD', DATE '2026-09-09', 1000001)", idMoto))
                .isInstanceOf(DataIntegrityViolationException.class);
        jdbc.update("INSERT INTO parqueadero.CARGO (ID_MOTO, TIPO, FECHA, VALOR) VALUES (?, 'DIA', DATE '2026-09-09', 6000)", idMoto);
    }

    // RN-10: la anulación lleva fecha, usuario y motivo, los tres o ninguno.
    @Test
    void laBaseRechazaUnaAnulacionAMedias() {
        Long id = cargos.saveAndFlush(cargo(motoConPlanMensual("2026-09-09"), "2026-09-09", "25000")).getId();

        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.CARGO SET FECHA_ANULACION = TIMESTAMP '2026-12-21 10:00:00' WHERE ID_CARGO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.CARGO SET FECHA_ANULACION = TIMESTAMP '2026-12-21 10:00:00', ANULADO_POR = 'admin@ejemplo.test' WHERE ID_CARGO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE parqueadero.CARGO SET MOTIVO_ANULACION = 'No usó el mes' WHERE ID_CARGO = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void laBaseRechazaUnCargoDeUnaMotoQueNoExiste() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.CARGO (ID_MOTO, TIPO, FECHA, VALOR) VALUES (-1, 'MENSUALIDAD', DATE '2026-09-09', 25000)"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void elAdaptadorTraeLosCargosAnuladosYLosDelClienteNadaMas() {
        Long idMoto = motoConPlanMensual("2026-09-09");
        Long anulado = cargos.saveAndFlush(cargo(idMoto, "2026-09-09", "25000")).getId();
        cargos.saveAndFlush(cargo(idMoto, "2026-10-09", "25000"));
        jdbc.update("UPDATE parqueadero.CARGO SET FECHA_ANULACION = TIMESTAMP '2026-12-21 10:00:00', ANULADO_POR = 'admin@ejemplo.test', MOTIVO_ANULACION = 'No usó el mes' WHERE ID_CARGO = ?", anulado);
        Long idAjeno = motoConPlanMensual("2026-09-20");
        cargos.saveAndFlush(cargo(idAjeno, "2026-09-20", "25000"));
        em.clear();

        Long idCliente = clienteRepository.findAll().stream().filter(c -> c.getMotos().stream()
                .anyMatch(m -> m.getId().equals(idMoto))).findFirst().orElseThrow().getId();
        assertThat(repositorio.cargosDelCliente(idCliente)).extracting(Cargo::fecha, Cargo::anulado)
                .containsExactly(tuple(LocalDate.of(2026, 10, 9), false),
                        tuple(LocalDate.of(2026, 9, 9), true));
    }

    // RF-04: la baja que cuenta es la primera entre la de la moto y la de su cliente; sin baja, nula.
    @Test
    void elAdaptadorArmaLaMotoConSusPlanesSinAnularYLaPrimeraBaja() {
        Long idMoto = motoConPlanMensual("2026-09-09");
        PlanMoto anulado = new PlanMoto();
        anulado.setMoto(moto);
        anulado.setTipo(TipoPlan.MENSUAL);
        anulado.setDesde(LocalDate.parse("2026-08-01"));
        anulado.setFechaAnulacion(LocalDateTime.parse("2026-08-02T10:00:00"));
        anulado.setAnuladoPor("admin@ejemplo.test");
        moto.getPlanes().add(anulado);
        moto.setFechaBaja(LocalDate.parse("2026-11-20"));
        cliente.setFechaBaja(LocalDate.parse("2026-10-09"));
        clienteRepository.saveAndFlush(cliente);
        em.clear();

        List<MotoACobrar> motos = repositorio.motosDelCliente(cliente.getId());

        assertThat(motos).singleElement().satisfies(m -> {
            assertThat(m.idMoto()).isEqualTo(idMoto);
            assertThat(m.descripcion()).isNull();
            assertThat(m.baja()).isEqualTo(LocalDate.of(2026, 10, 9));
            assertThat(m.planes()).singleElement().satisfies(p -> {
                assertThat(p.desde()).isEqualTo(LocalDate.of(2026, 9, 9));
                assertThat(p.mensual()).isTrue();
            });
        });
    }

    // D58(8): sin valor no hay fecha de inicio; con valor, la lee del negocio.
    @Test
    void laFechaDeInicioSeLeeDelNegocioYSinValorEstaVacia() {
        assertThat(repositorio.cuentaDesde()).isEmpty();

        Negocio fila = negocio.findById(Negocio.ID_UNICO).orElseThrow();
        fila.setCuentaDesde(LocalDate.parse("2026-09-01"));
        negocio.saveAndFlush(fila);

        assertThat(repositorio.cuentaDesde()).contains(LocalDate.of(2026, 9, 1));
    }
}

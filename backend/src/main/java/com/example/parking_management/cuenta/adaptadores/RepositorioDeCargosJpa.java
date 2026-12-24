package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Anulacion;
import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.CargoRepetidoException;
import com.example.parking_management.cuenta.dominio.ClienteDelCuaderno;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.PlanDeMoto;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.model.moto.PlanMoto;
import com.example.parking_management.model.moto.TipoPlan;
import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.repository.ClienteRepository;
import com.example.parking_management.repository.MotoRepository;
import com.example.parking_management.repository.NegocioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Guarda y lee cargos en CARGO y arma lo que el dominio necesita de las motos y del negocio. Las reglas de cuándo
// hay un cargo son del dominio; aquí solo se traduce de filas a registros.
@Component
class RepositorioDeCargosJpa implements RepositorioDeCargos {

    private final CargoJpaRepository cargos;
    private final ClienteRepository clientes;
    private final MotoRepository motos;
    private final NegocioRepository negocio;
    private final NombresDeUsuarios nombres;
    private final AuditorAware<String> auditor;
    private final Clock reloj;

    RepositorioDeCargosJpa(CargoJpaRepository cargos, ClienteRepository clientes, MotoRepository motos,
                           NegocioRepository negocio, NombresDeUsuarios nombres, AuditorAware<String> auditor,
                           Clock reloj) {
        this.cargos = cargos;
        this.clientes = clientes;
        this.motos = motos;
        this.negocio = negocio;
        this.nombres = nombres;
        this.auditor = auditor;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeElCliente(Long idCliente) {
        return clientes.existsById(idCliente);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocalDate> cuentaDesde() {
        return negocio.findById(Negocio.ID_UNICO).map(Negocio::getCuentaDesde);
    }

    // Edita la única fila de NEGOCIO que crea V2 (D50(4)).
    @Override
    @Transactional
    public void ponerCuentaDesde(LocalDate fecha) {
        Negocio fila = negocio.findById(Negocio.ID_UNICO)
                .orElseThrow(() -> new IllegalStateException("Falta la fila de NEGOCIO que crea V2"));
        fila.setCuentaDesde(fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public int umbralDeAtraso() {
        return negocio.findById(Negocio.ID_UNICO).map(Negocio::getUmbralAtraso)
                .orElseThrow(() -> new IllegalStateException("Falta la fila de NEGOCIO que crea V2"));
    }

    // D63(7): lo cambia la tarjeta «Atraso» de Configuración; el CHECK de V9 lo deja entre 1 y 30.
    @Override
    @Transactional
    public void ponerUmbralDeAtraso(int dias) {
        Negocio fila = negocio.findById(Negocio.ID_UNICO)
                .orElseThrow(() -> new IllegalStateException("Falta la fila de NEGOCIO que crea V2"));
        fila.setUmbralAtraso((short) dias);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MotoACobrar> motosDelCliente(Long idCliente) {
        return motos.findByClienteId(idCliente).stream().map(this::paraCobrar).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cargo> cargosDelCliente(Long idCliente) {
        UnaryOperator<String> nombre = nombres.porCorreo();
        return cargos.delCliente(idCliente).stream().map(c -> deFila(c, nombre)).toList();
    }

    // Cuatro consultas con cualquier número de clientes: clientes, motos con planes, cargos y usuarios (RNF-24).
    @Override
    @Transactional(readOnly = true)
    public List<ClienteDelCuaderno> clientesConSusCargos() {
        List<Moto> todas = motos.todasConSusPlanes();
        Map<Long, Long> clienteDeLaMoto = todas.stream()
                .collect(Collectors.toMap(Moto::getId, m -> m.getCliente().getId()));
        Map<Long, List<MotoACobrar>> motosPorCliente = todas.stream().collect(Collectors.groupingBy(
                m -> m.getCliente().getId(), Collectors.mapping(this::paraCobrar, Collectors.toList())));
        UnaryOperator<String> nombre = nombres.porCorreo();
        Map<Long, List<Cargo>> cargosPorCliente = cargos.findAll().stream().map(c -> deFila(c, nombre))
                .collect(Collectors.groupingBy(c -> clienteDeLaMoto.get(c.idMoto())));
        return clientes.findAll().stream()
                .map(c -> new ClienteDelCuaderno(c.getId(), c.getAlias(), c.getFechaBaja(),
                        motosPorCliente.getOrDefault(c.getId(), List.of()),
                        cargosPorCliente.getOrDefault(c.getId(), List.of()), List.of()))
                .toList();
    }

    private static Cargo deFila(CargoJpa c, UnaryOperator<String> nombre) {
        return new Cargo(c.getId(), c.getIdMoto(), c.getTipo(), c.getFecha(), c.getValor(),
                c.getFechaAnulacion() == null ? null
                        : new Anulacion(nombre.apply(c.getAnuladoPor()), c.getFechaAnulacion(),
                        c.getMotivoAnulacion()));
    }

    @Override
    @Transactional
    public boolean anular(Long idCargo, String motivo) {
        return cargos.anular(idCargo, LocalDateTime.now(reloj), auditor.getCurrentAuditor().orElseThrow(), motivo) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hayCargosSinAnularDeLaMoto(Long idMoto, LocalDate desde, LocalDate hastaAntesDe) {
        return cargos.haySinAnularDeLaMoto(idMoto, desde, tope(hastaAntesDe));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hayCargosSinAnularDeMensualidad(LocalDate desde, LocalDate hastaAntesDe) {
        return cargos.haySinAnularDeUnTipo(TipoDeCargo.MENSUALIDAD, desde, tope(hastaAntesDe));
    }

    // Un parámetro nulo no tiene tipo para PostgreSQL: sin límite se usa una fecha que ningún cargo alcanza.
    private static LocalDate tope(LocalDate hastaAntesDe) {
        return hastaAntesDe != null ? hastaAntesDe : LocalDate.of(9999, 12, 31);
    }

    // En PostgreSQL un choque aborta la transacción entera: por eso va en una sola, con rollback completo, y quien
    // llama relee en otra (CD-22).
    @Override
    @Transactional
    public void guardar(List<CargoNuevo> nuevos) {
        try {
            for (CargoNuevo cargo : nuevos) {
                CargoJpa fila = new CargoJpa();
                fila.setIdMoto(cargo.idMoto());
                fila.setTipo(TipoDeCargo.MENSUALIDAD);
                fila.setFecha(cargo.fecha());
                fila.setValor(cargo.valor());
                cargos.saveAndFlush(fila);
            }
        } catch (DataIntegrityViolationException e) {
            throw new CargoRepetidoException("Otra petición ya guardó uno de estos cargos", e);
        }
    }

    // La baja que cuenta es la primera entre la de la moto y la de su cliente (RF-04).
    private MotoACobrar paraCobrar(Moto moto) {
        List<PlanDeMoto> planes = moto.getPlanes().stream()
                .filter(p -> p.getFechaAnulacion() == null)
                .map(p -> new PlanDeMoto(p.getDesde(), p.getTipo() == TipoPlan.MENSUAL))
                .toList();
        LocalDate baja = Stream.of(moto.getFechaBaja(), moto.getCliente().getFechaBaja())
                .filter(f -> f != null).min(LocalDate::compareTo).orElse(null);
        return new MotoACobrar(moto.getId(), moto.getPlaca(), moto.getDescripcion(), planes, baja);
    }
}

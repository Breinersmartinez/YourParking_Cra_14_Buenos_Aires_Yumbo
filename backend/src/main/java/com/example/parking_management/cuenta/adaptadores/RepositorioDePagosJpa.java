package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Anulacion;
import com.example.parking_management.cuenta.dominio.Pago;
import com.example.parking_management.cuenta.dominio.PagoNuevo;
import com.example.parking_management.cuenta.dominio.PagoRecibido;
import com.example.parking_management.cuenta.dominio.RepositorioDePagos;
import com.example.parking_management.model.canal.CanalTransferencia;
import com.example.parking_management.model.receptor.Receptor;
import com.example.parking_management.repository.CanalTransferenciaRepository;
import com.example.parking_management.repository.ReceptorRepository;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

// Guarda y lee pagos en PAGO. La persona y el canal se leen por su nombre de hoy, porque el pago apunta a la fila y no
// copia el nombre (D59(3)); las dos listas son cortas y se leen enteras. Quien registró y quien anuló van por su
// nombre (D61(2)).
@Component
class RepositorioDePagosJpa implements RepositorioDePagos {

    private final PagoJpaRepository pagos;
    private final ReceptorRepository receptores;
    private final CanalTransferenciaRepository canales;
    private final NombresDeUsuarios nombres;
    private final AuditorAware<String> auditor;
    private final Clock reloj;

    RepositorioDePagosJpa(PagoJpaRepository pagos, ReceptorRepository receptores, CanalTransferenciaRepository canales,
                          NombresDeUsuarios nombres, AuditorAware<String> auditor, Clock reloj) {
        this.pagos = pagos;
        this.receptores = receptores;
        this.canales = canales;
        this.nombres = nombres;
        this.auditor = auditor;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pago> pagosDelCliente(Long idCliente) {
        Function<PagoJpa, Pago> dePago = traductor();
        return pagos.findByIdClienteOrderByFechaDescIdDesc(idCliente).stream().map(dePago).toList();
    }

    // Cuatro consultas con cualquier número de clientes: personas, canales, usuarios y pagos (RNF-24).
    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<Pago>> pagosPorCliente() {
        Function<PagoJpa, Pago> dePago = traductor();
        return pagos.findAll().stream().collect(Collectors.groupingBy(PagoJpa::getIdCliente,
                Collectors.mapping(dePago, Collectors.toList())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoRecibido> recibidosEn(YearMonth mes) {
        Map<Long, String> personas = personas();
        return pagos.findByFechaBetween(mes.atDay(1), mes.atEndOfMonth()).stream()
                .map(p -> new PagoRecibido(p.getIdReceptor(), personas.get(p.getIdReceptor()), p.getFecha(),
                        p.getMonto(), p.getFechaAnulacion() != null))
                .toList();
    }

    private Map<Long, String> personas() {
        return receptores.findAll().stream().collect(Collectors.toMap(Receptor::getId, Receptor::getNombre));
    }

    // Lee una vez las personas, los canales y los usuarios, y traduce cada fila con ellos.
    private Function<PagoJpa, Pago> traductor() {
        Map<Long, String> personas = personas();
        Map<Long, String> nombresDeCanal = canales.findAll().stream()
                .collect(Collectors.toMap(CanalTransferencia::getId, CanalTransferencia::getNombre));
        UnaryOperator<String> nombre = nombres.porCorreo();
        return p -> new Pago(p.getId(), p.getFecha(), p.getMonto(), p.getMetodo(),
                p.getIdCanal() == null ? null : nombresDeCanal.get(p.getIdCanal()),
                personas.get(p.getIdReceptor()), p.getNota(), nombre.apply(p.getCreatedBy()),
                new Timestamp(p.getCreationDate().getTime()).toLocalDateTime(),
                p.getFechaAnulacion() == null ? null
                        : new Anulacion(nombre.apply(p.getAnuladoPor()), p.getFechaAnulacion(),
                        p.getMotivoAnulacion()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Boolean> receptorActivo(Long idReceptor) {
        return receptores.findById(idReceptor).map(Receptor::isActivo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Boolean> canalActivo(Long idCanal) {
        return canales.findById(idCanal).map(CanalTransferencia::isActivo);
    }

    @Override
    @Transactional
    public boolean anular(Long idPago, String motivo) {
        return pagos.anular(idPago, LocalDateTime.now(reloj), auditor.getCurrentAuditor().orElseThrow(), motivo) == 1;
    }

    @Override
    @Transactional
    public void guardar(PagoNuevo nuevo) {
        PagoJpa fila = new PagoJpa();
        fila.setIdCliente(nuevo.idCliente());
        fila.setFecha(nuevo.fecha());
        fila.setMonto(nuevo.monto());
        fila.setMetodo(nuevo.metodo());
        fila.setIdCanal(nuevo.idCanal());
        fila.setIdReceptor(nuevo.idReceptor());
        fila.setNota(nuevo.nota());
        pagos.save(fila);
    }
}

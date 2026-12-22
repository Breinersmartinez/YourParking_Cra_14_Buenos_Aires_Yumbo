package com.example.parking_management.service;

import com.example.parking_management.dto.motoDTO.CambioDePlanRequest;
import com.example.parking_management.dto.motoDTO.MotoNuevaRequest;
import com.example.parking_management.dto.motoDTO.MotoRequest;
import com.example.parking_management.dto.motoDTO.MotoResponse;
import com.example.parking_management.dto.motoDTO.PlanRequest;
import com.example.parking_management.dto.motoDTO.PlanResponse;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import com.example.parking_management.model.cliente.Cliente;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.model.moto.PlanMoto;
import com.example.parking_management.model.moto.TipoPlan;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.repository.ClienteRepository;
import com.example.parking_management.repository.MotoRepository;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class MotoService {

    private final MotoRepository motoRepository;
    private final ClienteRepository clienteRepository;
    private final RepositorioDeCargos cargos;
    private final AuditorAware<String> auditor;
    private final Clock clock;

    public MotoService(MotoRepository motoRepository, ClienteRepository clienteRepository, RepositorioDeCargos cargos,
                       AuditorAware<String> auditor, Clock clock) {
        this.motoRepository = motoRepository;
        this.clienteRepository = clienteRepository;
        this.cargos = cargos;
        this.auditor = auditor;
        this.clock = clock;
    }

    @Transactional
    public MotoResponse agregar(Long idCliente, MotoNuevaRequest request) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NoEncontradoException("No existe ese cliente."));
        // D53(7), RF-04: un cliente de baja no recibe motos.
        if (cliente.getFechaBaja() != null) {
            throw new ConflictoException("El cliente está de baja: no recibe motos.");
        }
        return aRespuesta(motoRepository.save(nueva(cliente, request, "placa")));
    }

    @Transactional
    public MotoResponse actualizar(Long id, MotoRequest request) {
        Moto moto = buscar(id);
        revisarPlaca(request.getPlaca(), moto, "placa");
        moto.setPlaca(request.getPlaca());
        moto.setDescripcion(vacioANulo(request.getDescripcion()));
        return aRespuesta(moto);
    }

    @Transactional
    public MotoResponse cambiarPlan(Long id, CambioDePlanRequest request) {
        Moto moto = buscarParaTocarElPlan(id);
        revisarFechaLibre(moto, request.getDesde(), null);
        revisarQueNoSeaMensualAMensual(moto, request);
        agregarPlan(moto, request.getTipo(), request.getDesde());
        // La respuesta lleva el id del cambio nuevo, que la pantalla usa para anularlo (D53(14)).
        motoRepository.flush();
        return aRespuesta(moto);
    }

    // D54(1): un plan mal anotado no se reescribe, se anula y se crea otro, así queda lo que había (RN-10). D58(1): con
    // cargos sin anular en su vigencia no se corrige (CD-31).
    @Transactional
    public MotoResponse corregirPlan(Long id, Long idPlan, PlanRequest request) {
        Moto moto = buscarParaTocarElPlan(id);
        PlanMoto plan = buscarPlan(moto, idPlan);
        if (plan.getFechaAnulacion() != null) {
            throw new ConflictoException("Ese plan está anulado.");
        }
        revisarFechaLibre(moto, request.getDesde(), plan);
        revisarQueNoTengaCargos(moto, plan);
        anular(plan);
        agregarPlan(moto, request.getTipo(), request.getDesde());
        motoRepository.flush();
        return aRespuesta(moto);
    }

    // D53(14): anular sin reemplazo solo vale para un cambio que todavía no rige, y la moto no queda sin plan. El
    // vigente y los pasados solo se corrigen (D54(1)). La fila se conserva con la fecha y quién la anuló (RN-10).
    @Transactional
    public MotoResponse anularCambio(Long id, Long idPlan) {
        Moto moto = buscarParaTocarElPlan(id);
        PlanMoto plan = buscarPlan(moto, idPlan);
        if (plan.getFechaAnulacion() != null) {
            throw new ConflictoException("Ese cambio ya está anulado.");
        }
        if (!plan.getDesde().isAfter(LocalDate.now(clock))) {
            throw new ConflictoException("Ese plan ya rige: no se anula.");
        }
        boolean quedaOtro = moto.getPlanes().stream()
                .anyMatch(p -> p != plan && p.getFechaAnulacion() == null);
        if (!quedaOtro) {
            throw new ConflictoException("Es el único plan de la moto: no se anula.");
        }
        anular(plan);
        return aRespuesta(moto);
    }

    // RN-15: la baja de la última moto no da de baja al cliente.
    @Transactional
    public MotoResponse darDeBaja(Long id) {
        Moto moto = buscar(id);
        if (moto.getFechaBaja() != null) {
            throw new ConflictoException("La moto ya está de baja.");
        }
        moto.setFechaBaja(LocalDate.now(clock));
        return aRespuesta(moto);
    }

    // RN-01: la moto entra con su primer plan, que puede empezar en cualquier fecha (D53(12)).
    Moto nueva(Cliente cliente, MotoNuevaRequest request, String campoPlaca) {
        Moto moto = new Moto();
        moto.setCliente(cliente);
        revisarPlaca(request.getPlaca(), moto, campoPlaca);
        moto.setPlaca(request.getPlaca());
        moto.setDescripcion(vacioANulo(request.getDescripcion()));
        agregarPlan(moto, request.getPlan().getTipo(), request.getPlan().getDesde());
        cliente.getMotos().add(moto);
        return moto;
    }

    // D53(5): rige el plan sin anular de mayor DESDE hasta hoy; los posteriores son cambios programados.
    MotoResponse aRespuesta(Moto moto) {
        LocalDate hoy = LocalDate.now(clock);
        PlanResponse vigente = null;
        List<PlanResponse> anteriores = new ArrayList<>();
        List<PlanResponse> programados = new ArrayList<>();
        List<PlanMoto> validos = moto.getPlanes().stream()
                .filter(plan -> plan.getFechaAnulacion() == null)
                .sorted(Comparator.comparing(PlanMoto::getDesde))
                .toList();
        for (PlanMoto plan : validos) {
            PlanResponse respuesta = new PlanResponse(plan.getId(), plan.getTipo(), plan.getDesde());
            if (plan.getDesde().isAfter(hoy)) {
                programados.add(respuesta);
            } else {
                if (vigente != null) {
                    anteriores.add(vigente);
                }
                vigente = respuesta;
            }
        }
        return new MotoResponse(moto.getId(), moto.getPlaca(), moto.getDescripcion(), moto.getFechaBaja(), vigente,
                anteriores, programados);
    }

    // D53(7): la placa no se repite entre motos activas de clientes activos. Una moto o un cliente de baja no la
    // ocupa, así que su placa no se revisa. El mensaje nombra al cliente para encontrar la moto (boceto de BSM-20).
    private void revisarPlaca(String placa, Moto moto, String campo) {
        if (placa == null || moto.getFechaBaja() != null || moto.getCliente().getFechaBaja() != null) {
            return;
        }
        for (Moto otra : motoRepository.activasConPlaca(placa)) {
            if (!Objects.equals(otra.getId(), moto.getId())) {
                throw new ConflictoException(
                        "Esa placa ya está en una moto activa de " + otra.getCliente().getAlias() + ".", campo);
            }
        }
    }

    private void agregarPlan(Moto moto, TipoPlan tipo, LocalDate desde) {
        PlanMoto plan = new PlanMoto();
        plan.setMoto(moto);
        plan.setTipo(tipo);
        plan.setDesde(desde);
        moto.getPlanes().add(plan);
    }

    // D53(12): dos planes sin anular no empiezan el mismo día; la fecha de uno anulado sí se vuelve a usar (D53(14)).
    private static void revisarFechaLibre(Moto moto, LocalDate desde, PlanMoto corregido) {
        boolean ocupada = moto.getPlanes().stream()
                .anyMatch(p -> p != corregido && p.getFechaAnulacion() == null && p.getDesde().equals(desde));
        if (ocupada) {
            throw new ConflictoException("Ya hay un plan desde esa fecha.", "desde");
        }
    }

    // D58(15), CD-33: sin prorrateo y con el día de pago igual al de ingreso (RN-02), pasar de mensual a mensual
    // cobraría dos veces el mismo tramo; el día de pago se mueve corrigiendo el plan. Se compara con el plan sin
    // anular que rige en la fecha del cambio, no con el de hoy: así vale también para un cambio programado.
    private static void revisarQueNoSeaMensualAMensual(Moto moto, CambioDePlanRequest request) {
        boolean rigeMensual = moto.getPlanes().stream()
                .filter(p -> p.getFechaAnulacion() == null && !p.getDesde().isAfter(request.getDesde()))
                .max(Comparator.comparing(PlanMoto::getDesde))
                .map(p -> p.getTipo() == TipoPlan.MENSUAL).orElse(false);
        if (rigeMensual && request.getTipo() == TipoPlan.MENSUAL) {
            throw new ConflictoException("La moto ya es mensual", "tipo");
        }
    }

    // CD-31: el plan rige hasta antes de que empiece el siguiente sin anular.
    private void revisarQueNoTengaCargos(Moto moto, PlanMoto plan) {
        LocalDate hastaAntesDe = moto.getPlanes().stream()
                .filter(p -> p != plan && p.getFechaAnulacion() == null && p.getDesde().isAfter(plan.getDesde()))
                .map(PlanMoto::getDesde).min(Comparator.naturalOrder()).orElse(null);
        if (cargos.hayCargosSinAnularDeLaMoto(moto.getId(), plan.getDesde(), hastaAntesDe)) {
            throw new ConflictoException("Ya tiene mensualidades anotadas: el plan no se corrige.");
        }
    }

    private void anular(PlanMoto plan) {
        plan.setFechaAnulacion(LocalDateTime.now(clock));
        plan.setAnuladoPor(auditor.getCurrentAuditor().orElseThrow());
    }

    private static PlanMoto buscarPlan(Moto moto, Long idPlan) {
        return moto.getPlanes().stream()
                .filter(p -> p.getId().equals(idPlan))
                .findFirst()
                .orElseThrow(() -> new NoEncontradoException("La moto no tiene ese plan."));
    }

    // D54(2): de baja la moto o su cliente, el plan queda como estaba.
    private Moto buscarParaTocarElPlan(Long id) {
        Moto moto = buscar(id);
        if (moto.getFechaBaja() != null || moto.getCliente().getFechaBaja() != null) {
            throw new ConflictoException("Está de baja: el plan no se cambia.");
        }
        return moto;
    }

    private Moto buscar(Long id) {
        return motoRepository.findById(id).orElseThrow(() -> new NoEncontradoException("No existe esa moto."));
    }

    private static String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }
}

package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.PlanDeMoto;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.model.moto.PlanMoto;
import com.example.parking_management.model.moto.TipoPlan;
import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.repository.MotoRepository;
import com.example.parking_management.repository.NegocioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// Guarda y lee cargos en CARGO y arma lo que el dominio necesita de las motos y del negocio. Las reglas de cuándo
// hay un cargo son del dominio; aquí solo se traduce de filas a registros.
@Component
class RepositorioDeCargosJpa implements RepositorioDeCargos {

    private final CargoJpaRepository cargos;
    private final MotoRepository motos;
    private final NegocioRepository negocio;

    RepositorioDeCargosJpa(CargoJpaRepository cargos, MotoRepository motos, NegocioRepository negocio) {
        this.cargos = cargos;
        this.motos = motos;
        this.negocio = negocio;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocalDate> cuentaDesde() {
        return negocio.findById(Negocio.ID_UNICO).map(Negocio::getCuentaDesde);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MotoACobrar> motosDelCliente(Long idCliente) {
        return motos.findByClienteId(idCliente).stream().map(this::paraCobrar).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cargo> cargosDelCliente(Long idCliente) {
        return cargos.delCliente(idCliente).stream()
                .map(c -> new Cargo(c.getId(), c.getIdMoto(), c.getTipo(), c.getFecha(), c.getValor(),
                        c.getFechaAnulacion() != null))
                .toList();
    }

    @Override
    public void guardar(CargoNuevo cargo) {
        CargoJpa fila = new CargoJpa();
        fila.setIdMoto(cargo.idMoto());
        fila.setTipo(TipoDeCargo.MENSUALIDAD);
        fila.setFecha(cargo.fecha());
        fila.setValor(cargo.valor());
        cargos.saveAndFlush(fila);
    }

    // La baja que cuenta es la primera entre la de la moto y la de su cliente (RF-04).
    private MotoACobrar paraCobrar(Moto moto) {
        List<PlanDeMoto> planes = moto.getPlanes().stream()
                .filter(p -> p.getFechaAnulacion() == null)
                .map(p -> new PlanDeMoto(p.getDesde(), p.getTipo() == TipoPlan.MENSUAL))
                .toList();
        LocalDate baja = Stream.of(moto.getFechaBaja(), moto.getCliente().getFechaBaja())
                .filter(f -> f != null).min(LocalDate::compareTo).orElse(null);
        return new MotoACobrar(moto.getId(), planes, baja);
    }
}

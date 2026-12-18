package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.FilasDePrecios;
import com.example.parking_management.cuenta.dominio.Precio;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.model.moto.Moto;
import com.example.parking_management.repository.MotoRepository;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Guarda y lee las series de precios en PRECIO y PRECIO_PROPIO. Anular pone la fecha de America/Bogota y el usuario con
// login, sin borrar la fila (RN-10, RN-14). Las reglas de vigencia no están aquí: son de SeriePrecios.
@Component
class RepositorioDePreciosJpa implements RepositorioDePrecios {

    private final PrecioJpaRepository precios;
    private final PrecioPropioJpaRepository propios;
    private final MotoRepository motos;
    private final AuditorAware<String> auditor;
    private final Clock reloj;

    RepositorioDePreciosJpa(PrecioJpaRepository precios, PrecioPropioJpaRepository propios, MotoRepository motos,
                            AuditorAware<String> auditor, Clock reloj) {
        this.precios = precios;
        this.propios = propios;
        this.motos = motos;
        this.auditor = auditor;
        this.reloj = reloj;
    }

    @Override
    public FilasDePrecios deConcepto(Concepto concepto) {
        return new FilasDeUnConcepto(concepto);
    }

    @Override
    public Optional<Concepto> conceptoDelPrecio(Long idPrecio) {
        return precios.findById(idPrecio).map(PrecioJpa::getConcepto);
    }

    @Override
    public Optional<FilasDePrecios> deMoto(Long idMoto) {
        return motos.existsById(idMoto) ? Optional.of(new FilasDeUnaMoto(idMoto)) : Optional.empty();
    }

    @Override
    public boolean motoDeBaja(Long idMoto) {
        Moto moto = motos.findById(idMoto).orElseThrow();
        return moto.getFechaBaja() != null || moto.getCliente().getFechaBaja() != null;
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }

    private String usuario() {
        return auditor.getCurrentAuditor().orElseThrow();
    }

    private final class FilasDeUnConcepto implements FilasDePrecios {

        private final Concepto concepto;

        FilasDeUnConcepto(Concepto concepto) {
            this.concepto = concepto;
        }

        @Override
        public List<Precio> filas() {
            return precios.findByConcepto(concepto).stream()
                    .map(p -> new Precio(p.getId(), p.getValor(), p.getDesde(), p.getFechaAnulacion() != null))
                    .toList();
        }

        @Override
        public void agregar(BigDecimal valor, LocalDate desde) {
            PrecioJpa fila = new PrecioJpa();
            fila.setConcepto(concepto);
            fila.setValor(valor);
            fila.setDesde(desde);
            precios.save(fila);
        }

        @Override
        public void anular(Long id) {
            PrecioJpa fila = precios.findById(id).orElseThrow();
            fila.setFechaAnulacion(ahora());
            fila.setAnuladoPor(usuario());
        }
    }

    private final class FilasDeUnaMoto implements FilasDePrecios {

        private final Long idMoto;

        FilasDeUnaMoto(Long idMoto) {
            this.idMoto = idMoto;
        }

        @Override
        public List<Precio> filas() {
            return propios.findByIdMoto(idMoto).stream()
                    .map(p -> new Precio(p.getId(), p.getValor(), p.getDesde(), p.getFechaAnulacion() != null))
                    .toList();
        }

        @Override
        public void agregar(BigDecimal valor, LocalDate desde) {
            PrecioPropioJpa fila = new PrecioPropioJpa();
            fila.setIdMoto(idMoto);
            fila.setValor(valor);
            fila.setDesde(desde);
            propios.save(fila);
        }

        @Override
        public void anular(Long id) {
            PrecioPropioJpa fila = propios.findById(id).orElseThrow();
            fila.setFechaAnulacion(ahora());
            fila.setAnuladoPor(usuario());
        }
    }
}

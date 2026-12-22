package com.example.parking_management.service;

import com.example.parking_management.dto.receptorDTO.ReceptorRequest;
import com.example.parking_management.dto.receptorDTO.ReceptorResponse;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import com.example.parking_management.model.receptor.Receptor;
import com.example.parking_management.repository.ReceptorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lista de quién recibe el dinero (RF-27, D14, D59). Nadie se borra: desactivar solo lo saca de los pagos nuevos
// (RN-10) y activar lo devuelve (D59(2)).
@Service
public class ReceptorService {

    private final ReceptorRepository receptorRepository;

    public ReceptorService(ReceptorRepository receptorRepository) {
        this.receptorRepository = receptorRepository;
    }

    @Transactional(readOnly = true)
    public List<ReceptorResponse> listar() {
        return receptorRepository.findAllByOrderByActivoDescNombreAsc().stream().map(this::respuesta).toList();
    }

    // D59(5): «Marta» y «marta» son la misma persona, esté activa o no.
    @Transactional
    public ReceptorResponse agregar(ReceptorRequest request) {
        String nombre = request.getNombre().strip();
        if (receptorRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya está en la lista.", "nombre");
        }
        Receptor receptor = new Receptor();
        receptor.setNombre(nombre);
        return respuesta(receptorRepository.save(receptor));
    }

    // D59(3): el pago apunta a la fila, así que el nombre nuevo se ve también en los pagos anteriores.
    @Transactional
    public ReceptorResponse renombrar(Long id, ReceptorRequest request) {
        Receptor receptor = buscar(id);
        String nombre = request.getNombre().strip();
        if (receptorRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya está en la lista.", "nombre");
        }
        receptor.setNombre(nombre);
        return respuesta(receptor);
    }

    @Transactional
    public ReceptorResponse ponerActivo(Long id, boolean activo) {
        Receptor receptor = buscar(id);
        receptor.setActivo(activo);
        return respuesta(receptor);
    }

    private Receptor buscar(Long id) {
        return receptorRepository.findById(id).orElseThrow(() -> new NoEncontradoException("No existe esa persona."));
    }

    private ReceptorResponse respuesta(Receptor receptor) {
        return new ReceptorResponse(receptor.getId(), receptor.getNombre(), receptor.isActivo());
    }
}

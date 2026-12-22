package com.example.parking_management.service;

import com.example.parking_management.dto.canalDTO.CanalRequest;
import com.example.parking_management.dto.canalDTO.CanalResponse;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import com.example.parking_management.model.canal.CanalTransferencia;
import com.example.parking_management.repository.CanalTransferenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lista de canales de la transferencia (RF-28, RN-12, D59): uno nuevo se agrega sin programar. Ninguno se borra:
// desactivar solo lo saca de los pagos nuevos (RN-10) y activar lo devuelve (D59(2)).
@Service
public class CanalTransferenciaService {

    private final CanalTransferenciaRepository canalRepository;

    public CanalTransferenciaService(CanalTransferenciaRepository canalRepository) {
        this.canalRepository = canalRepository;
    }

    @Transactional(readOnly = true)
    public List<CanalResponse> listar() {
        return canalRepository.findAllByOrderByActivoDescNombreAsc().stream().map(this::respuesta).toList();
    }

    // D59(5): «Nequi» y «NEQUI» son el mismo canal, esté activo o no.
    @Transactional
    public CanalResponse agregar(CanalRequest request) {
        String nombre = request.getNombre().strip();
        if (canalRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya está en la lista.", "nombre");
        }
        CanalTransferencia canal = new CanalTransferencia();
        canal.setNombre(nombre);
        return respuesta(canalRepository.save(canal));
    }

    // D59(3): el pago apunta a la fila, así que el nombre nuevo se ve también en los pagos anteriores.
    @Transactional
    public CanalResponse renombrar(Long id, CanalRequest request) {
        CanalTransferencia canal = buscar(id);
        String nombre = request.getNombre().strip();
        if (canalRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya está en la lista.", "nombre");
        }
        canal.setNombre(nombre);
        return respuesta(canal);
    }

    @Transactional
    public CanalResponse ponerActivo(Long id, boolean activo) {
        CanalTransferencia canal = buscar(id);
        canal.setActivo(activo);
        return respuesta(canal);
    }

    private CanalTransferencia buscar(Long id) {
        return canalRepository.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese canal."));
    }

    private CanalResponse respuesta(CanalTransferencia canal) {
        return new CanalResponse(canal.getId(), canal.getNombre(), canal.isActivo());
    }
}

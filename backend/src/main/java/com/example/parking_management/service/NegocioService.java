package com.example.parking_management.service;

import com.example.parking_management.dto.negocioDTO.NegocioRequest;
import com.example.parking_management.dto.negocioDTO.NegocioResponse;
import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.repository.NegocioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NegocioService {

    private final NegocioRepository negocioRepository;

    public NegocioService(NegocioRepository negocioRepository) {
        this.negocioRepository = negocioRepository;
    }

    @Transactional(readOnly = true)
    public NegocioResponse leer() {
        return aRespuesta(fila());
    }

    // Edita la única fila que crea V2; nunca inserta otra (D50(4)).
    @Transactional
    public NegocioResponse actualizar(NegocioRequest request) {
        Negocio negocio = fila();
        negocio.setNombre(request.getNombre().strip());
        negocio.setWhatsapp(vacioANulo(request.getWhatsapp()));
        negocio.setDireccion(vacioANulo(request.getDireccion()));
        return aRespuesta(negocioRepository.save(negocio));
    }

    // Sin la fila la base no quedó como la deja V2: es un error del despliegue, no del usuario.
    private Negocio fila() {
        return negocioRepository.findById(Negocio.ID_UNICO)
                .orElseThrow(() -> new IllegalStateException("Falta la fila de NEGOCIO que crea V2"));
    }

    private static String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private static NegocioResponse aRespuesta(Negocio negocio) {
        return new NegocioResponse(negocio.getNombre(), negocio.getWhatsapp(), negocio.getDireccion());
    }
}

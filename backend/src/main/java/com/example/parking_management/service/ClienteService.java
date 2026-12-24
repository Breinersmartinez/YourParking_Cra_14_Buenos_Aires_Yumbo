package com.example.parking_management.service;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.PagoNoPermitidoException;
import com.example.parking_management.dto.clienteDTO.AltaClienteRequest;
import com.example.parking_management.dto.clienteDTO.ClienteRequest;
import com.example.parking_management.dto.clienteDTO.ClienteResponse;
import com.example.parking_management.dto.motoDTO.MotoNuevaRequest;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import com.example.parking_management.model.cliente.Cliente;
import com.example.parking_management.repository.ClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final MotoService motoService;
    private final LibroDeCuenta libro;
    private final Clock clock;

    public ClienteService(ClienteRepository clienteRepository, MotoService motoService, LibroDeCuenta libro,
                          Clock clock) {
        this.clienteRepository = clienteRepository;
        this.motoService = motoService;
        this.libro = libro;
        this.clock = clock;
    }

    // Activos y de baja juntos: la pantalla los separa en dos pestañas (RF-04).
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll(Sort.by("alias", "id")).stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse leer(Long id) {
        return aRespuesta(buscar(id));
    }

    // RN-01: el cliente entra con sus motos y el plan inicial de cada una, todo o nada. D58(3): el primer pago, si
    // viene, va en la misma transacción, con las reglas de cualquier pago; si no pasa, el cliente tampoco queda.
    @Transactional
    public ClienteResponse crear(AltaClienteRequest request) {
        Cliente cliente = new Cliente();
        copiar(request, cliente);
        Set<String> placas = new HashSet<>();
        for (int i = 0; i < request.getMotos().size(); i++) {
            MotoNuevaRequest moto = request.getMotos().get(i);
            String campo = "motos[" + i + "].placa";
            if (moto.getPlaca() != null && !placas.add(moto.getPlaca())) {
                throw new ConflictoException("Esa placa ya está en otra moto de este cliente.", campo);
            }
            motoService.nueva(cliente, moto, campo);
        }
        Cliente guardado = clienteRepository.save(cliente);
        if (request.getPagoInicial() != null) {
            registrarPagoInicial(guardado.getId(), request);
        }
        return aRespuesta(guardado);
    }

    // El error va junto a su casilla de «Primer pago» (spec 04-pago-inicial, 4.3).
    private void registrarPagoInicial(Long idCliente, AltaClienteRequest request) {
        try {
            libro.registrarPago(request.getPagoInicial().paraCliente(idCliente));
        } catch (PagoNoPermitidoException e) {
            throw new ConflictoException(e.getMessage(), "pagoInicial." + e.getCampo());
        }
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        copiar(request, cliente);
        return aRespuesta(cliente);
    }

    // RF-04: la baja deja la fila con su fecha; sus motos dejan de contar como activas sin tocarlas (D53(7)).
    @Transactional
    public ClienteResponse darDeBaja(Long id) {
        Cliente cliente = buscar(id);
        if (cliente.getFechaBaja() != null) {
            throw new ConflictoException("El cliente ya está de baja.");
        }
        cliente.setFechaBaja(LocalDate.now(clock));
        return aRespuesta(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese cliente."));
    }

    private static void copiar(ClienteRequest request, Cliente cliente) {
        cliente.setAlias(request.getAlias().strip());
        cliente.setTelefono(vacioANulo(request.getTelefono()));
        cliente.setNota(vacioANulo(request.getNota()));
    }

    private static String vacioANulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private ClienteResponse aRespuesta(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getAlias(), cliente.getTelefono(), cliente.getNota(),
                cliente.getFechaBaja(), cliente.getMotos().stream().map(motoService::aRespuesta).toList());
    }
}

package com.example.parking_management.dto.clienteDTO;

import com.example.parking_management.dto.motoDTO.MotoResponse;

import java.time.LocalDate;
import java.util.List;

public record ClienteResponse(Long id, String alias, String telefono, String nota, LocalDate fechaBaja,
                              List<MotoResponse> motos) {
}

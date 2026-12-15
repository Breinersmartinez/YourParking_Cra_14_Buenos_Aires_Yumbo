package com.example.parking_management.dto.clienteDTO;

import com.example.parking_management.dto.motoDTO.MotoNuevaRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// RN-01: el cliente entra con una o más motos, cada una con su plan inicial.
@Getter
@Setter
@NoArgsConstructor
public class AltaClienteRequest extends ClienteRequest {
    @NotEmpty(message = "agregue al menos una moto")
    private List<@Valid MotoNuevaRequest> motos;
}

package com.example.parking_management.dto.clienteDTO;

import com.example.parking_management.cuenta.adaptadores.PagoRequest;
import com.example.parking_management.dto.motoDTO.MotoNuevaRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// RN-01: el cliente entra con una o más motos, cada una con su plan inicial. D58(3): el primer pago es opcional y
// trae los campos y las reglas de cualquier pago.
@Getter
@Setter
@NoArgsConstructor
public class AltaClienteRequest extends ClienteRequest {
    @NotEmpty(message = "agregue al menos una moto")
    private List<@NotNull(message = "complete los datos de la moto") @Valid MotoNuevaRequest> motos;

    @Valid
    private PagoRequest pagoInicial;
}

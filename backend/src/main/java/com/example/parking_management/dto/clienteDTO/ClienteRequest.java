package com.example.parking_management.dto.clienteDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Datos del cliente, sin cédula (RF-01, D53(9)).
@Getter
@Setter
@NoArgsConstructor
public class ClienteRequest {
    @NotBlank(message = "escriba el alias")
    @Size(max = 80)
    private String alias;

    // RF-01: los 10 dígitos del celular, como el WhatsApp del negocio. Vacío deja al cliente sin teléfono.
    @Pattern(regexp = "(3[0-9]{9})?", message = "escriba los 10 dígitos del celular, sin el 57 ni espacios")
    private String telefono;

    @Size(max = 500)
    private String nota;
}

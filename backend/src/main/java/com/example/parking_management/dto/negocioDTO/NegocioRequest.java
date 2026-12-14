package com.example.parking_management.dto.negocioDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NegocioRequest {
    @NotBlank
    @Size(max = 80)
    private String nombre;

    // RF-37: los 10 dígitos del celular, sin el 57, que agrega el enlace de wa.me. Vacío borra el número.
    @Pattern(regexp = "(3[0-9]{9})?", message = "escriba los 10 dígitos del celular, sin el 57 ni espacios")
    private String whatsapp;

    @Size(max = 160)
    private String direccion;
}

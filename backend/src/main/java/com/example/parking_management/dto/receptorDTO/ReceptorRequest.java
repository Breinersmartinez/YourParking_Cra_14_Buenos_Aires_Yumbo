package com.example.parking_management.dto.receptorDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Nombre de hasta 40 letras, como la columna (D59(5)). Los espacios de los extremos se quitan al recibirlo, antes de
// validar: «  Marta  » cabe aunque con espacios pase de 40.
@Getter
@Setter
@NoArgsConstructor
public class ReceptorRequest {
    @NotBlank(message = "Escriba el nombre.")
    @Size(max = 40, message = "El nombre va hasta 40 letras.")
    private String nombre;

    public void setNombre(String nombre) {
        this.nombre = nombre == null ? null : nombre.strip();
    }
}

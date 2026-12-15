package com.example.parking_management.dto.motoDTO;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Locale;

// RF-02: la placa es opcional; la descripción distingue las motos sin placa.
@Getter
@NoArgsConstructor
public class MotoRequest {
    @Pattern(regexp = "[A-Z0-9]{5,6}", message = "la placa lleva 5 o 6 letras y números, como ABC12D")
    private String placa;

    @Setter
    @Size(max = 80)
    private String descripcion;

    // RF-02: «abc 12d» y «ABC12D» son la misma placa, así que se guarda sin espacios y en mayúsculas; vacía, no hay.
    public void setPlaca(String placa) {
        String limpia = placa == null ? "" : placa.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        this.placa = limpia.isEmpty() ? null : limpia;
    }
}

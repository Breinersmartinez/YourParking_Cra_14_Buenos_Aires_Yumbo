package com.example.parking_management.cuenta.adaptadores;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// El motivo de una anulación (RN-10): obligatorio y hasta 200 letras. Los mensajes son los aprobados para la ventana.
// Si existe, si es de ese cliente y si ya estaba anulado lo decide el caso de uso (LibroDeCuenta).
@Getter
@Setter
@NoArgsConstructor
public class AnulacionRequest {
    @NotBlank(message = "Escriba el motivo.")
    @Size(max = 200, message = "El motivo va hasta 200 letras.")
    private String motivo;

    // Los espacios de los lados no cuentan para las 200 letras.
    public void setMotivo(String motivo) {
        this.motivo = motivo == null ? null : motivo.strip();
    }
}

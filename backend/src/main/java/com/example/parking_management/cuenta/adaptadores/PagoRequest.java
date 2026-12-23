package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.MetodoDePago;
import com.example.parking_management.cuenta.dominio.PagoNuevo;
import com.example.parking_management.dto.NoAntesDelCuaderno;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un pago tal como llega de la ventana (RF-06, RF-27, RF-28): pesos enteros de $1 a $1.000.000 (D60(5)), fecha desde
// la del cuaderno (D55) y quien recibió obligatorio (D58(10)). Que la fecha no sea futura y que la persona y el canal
// sigan activos lo decide el caso de uso, con el reloj de Bogotá. Los mensajes son los aprobados para la pantalla.
@Getter
@Setter
@NoArgsConstructor
public class PagoRequest {
    @NotNull(message = "Escriba el monto.")
    @Digits(integer = 7, fraction = 0, message = "El monto va de $1 a $1.000.000.")
    @DecimalMin(value = "1", message = "El monto va de $1 a $1.000.000.")
    @DecimalMax(value = "1000000", message = "El monto va de $1 a $1.000.000.")
    private BigDecimal monto;

    @NotNull(message = "Escriba la fecha.")
    @NoAntesDelCuaderno(message = "La fecha no puede ser antes del 1 ene 2025.")
    private LocalDate fecha;

    @NotNull(message = "Elija cómo pagó.")
    private MetodoDePago metodo;

    private Long idCanal;

    @NotNull(message = "Elija quién recibió el dinero.")
    private Long idReceptor;

    @Size(max = 200, message = "La nota va hasta 200 letras.")
    private String nota;

    // Una nota de solo espacios queda sin nota.
    public void setNota(String nota) {
        this.nota = nota == null || nota.isBlank() ? null : nota.strip();
    }

    // D58(10): el canal solo va en una transferencia. La pantalla no lo ofrece en efectivo.
    @AssertTrue(message = "El canal va solo con transferencia.")
    public boolean isCanalSoloConTransferencia() {
        return idCanal == null || metodo == MetodoDePago.TRANSFERENCIA;
    }

    PagoNuevo paraCliente(Long idCliente) {
        return new PagoNuevo(idCliente, fecha, monto, metodo, idCanal, idReceptor, nota);
    }
}

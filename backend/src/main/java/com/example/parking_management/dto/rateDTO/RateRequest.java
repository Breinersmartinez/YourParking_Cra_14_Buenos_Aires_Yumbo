package com.example.parking_management.dto.rateDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateRequest {
    @NotBlank
    @Size(max = 255)
    private String tipoVehiculo;

    @PositiveOrZero
    private BigDecimal precioHora;

    @PositiveOrZero
    private BigDecimal precioFraccion;

    @PositiveOrZero
    private BigDecimal precioDia;

    @PositiveOrZero
    private BigDecimal precioMes;

    @PositiveOrZero
    private BigDecimal precioAnio;

    private LocalDate fechaVigenciaInicio;
    private LocalDate fechaVigenciaFin;
}

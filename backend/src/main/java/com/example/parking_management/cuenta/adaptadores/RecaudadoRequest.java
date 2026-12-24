package com.example.parking_management.cuenta.adaptadores;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.YearMonth;
import java.util.Optional;

// El mes de lo recaudado, como 2026-11 (D62(6)). Sin mes, el caso de uso toma el de hoy. Ninguno antes de enero de
// 2025, el año más antiguo del cuaderno (D55). Solo valida la forma: qué pagos entran lo decide Recaudado.
@Getter
@Setter
@NoArgsConstructor
public class RecaudadoRequest {
    @Pattern(regexp = "(202[5-9]|20[3-9]\\d|2[1-9]\\d\\d)-(0[1-9]|1[0-2])",
            message = "Escriba el mes como 2026-11, desde 2025-01.")
    private String mes;

    Optional<YearMonth> elMes() {
        return Optional.ofNullable(mes).map(YearMonth::parse);
    }
}

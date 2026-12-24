package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Recaudado;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

// Lo recaudado en el mes por quien recibió el dinero, con su nombre de hoy, y el total (RF-27, CD-23, D59(3)).
// Solo traduce: qué pagos cuentan y cómo se suman lo decide Recaudado. No separa por método ni por canal (I5).
public record RecaudadoResponse(YearMonth mes, BigDecimal total, List<PorPersonaResponse> porPersona) {

    public record PorPersonaResponse(Long idReceptor, String nombre, BigDecimal total) {
    }

    static RecaudadoResponse de(Recaudado recaudado) {
        return new RecaudadoResponse(recaudado.mes(), recaudado.total(), recaudado.porPersona().stream()
                .map(p -> new PorPersonaResponse(p.idReceptor(), p.nombre(), p.total())).toList());
    }
}

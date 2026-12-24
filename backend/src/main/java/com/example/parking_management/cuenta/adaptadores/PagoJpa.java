package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.audit.Auditable;
import com.example.parking_management.cuenta.dominio.MetodoDePago;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Fila de PAGO: lo que pagó un cliente, quién recibió el dinero y por dónde (RF-06, RF-27, RF-28). Quién lo registró
// es el creador de la auditoría (D14). No guarda qué cargos cubre: se calcula al leer (D58(1)). Se anula sin borrar
// (RN-10): fecha, usuario (su correo) y motivo, como el cargo.
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "PAGO")
public class PagoJpa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PAGO")
    private Long id;

    @Column(name = "ID_CLIENTE", nullable = false)
    private Long idCliente;

    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    @Column(name = "MONTO", nullable = false, precision = 9, scale = 0)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(name = "METODO", nullable = false, length = 20)
    private MetodoDePago metodo;

    @Column(name = "ID_CANAL")
    private Long idCanal;

    @Column(name = "ID_RECEPTOR", nullable = false)
    private Long idReceptor;

    @Column(name = "NOTA", length = 200)
    private String nota;

    @Column(name = "FECHA_ANULACION")
    private LocalDateTime fechaAnulacion;

    @Column(name = "ANULADO_POR")
    private String anuladoPor;

    @Column(name = "MOTIVO_ANULACION", length = 200)
    private String motivoAnulacion;
}

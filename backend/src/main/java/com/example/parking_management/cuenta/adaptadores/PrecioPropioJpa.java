package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Fila de PRECIO_PROPIO: el precio de una moto por días desde una fecha (RF-17, D57(4)). Sin valor, vuelve a la
// tarifa estándar. Se anula con fecha y usuario, sin borrar (D57(2), RN-10).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "PRECIO_PROPIO")
public class PrecioPropioJpa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PRECIO_PROPIO")
    private Long id;

    @Column(name = "ID_MOTO", nullable = false)
    private Long idMoto;

    @Column(name = "VALOR", precision = 9, scale = 0)
    private BigDecimal valor;

    @Column(name = "DESDE", nullable = false)
    private LocalDate desde;

    @Column(name = "FECHA_ANULACION")
    private LocalDateTime fechaAnulacion;

    @Column(name = "ANULADO_POR")
    private String anuladoPor;
}

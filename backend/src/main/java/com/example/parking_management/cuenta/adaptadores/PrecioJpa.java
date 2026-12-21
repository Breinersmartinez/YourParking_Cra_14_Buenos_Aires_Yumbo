package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.audit.Auditable;
import com.example.parking_management.cuenta.dominio.Concepto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Fila de PRECIO: el precio de un concepto desde una fecha (RF-16, RN-09). Se anula con fecha y usuario, sin borrar
// (D57(2), RN-10). Las reglas de vigencia son del dominio, no de esta clase.
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "PRECIO")
public class PrecioJpa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PRECIO")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "CONCEPTO", nullable = false, length = 20)
    private Concepto concepto;

    @Column(name = "VALOR", nullable = false, precision = 9, scale = 0)
    private BigDecimal valor;

    @Column(name = "DESDE", nullable = false)
    private LocalDate desde;

    @Column(name = "FECHA_ANULACION")
    private LocalDateTime fechaAnulacion;

    @Column(name = "ANULADO_POR")
    private String anuladoPor;
}

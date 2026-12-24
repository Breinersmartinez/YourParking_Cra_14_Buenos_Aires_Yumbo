package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.audit.Auditable;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Fila de CARGO: lo que se cobra a una moto por el ciclo de una fecha, con el valor de ese día (RF-05, RN-09). La
// base impide repetir (moto, tipo, fecha) aunque el primero esté anulado. Se anula con fecha, usuario y motivo, sin
// borrar (RN-10): el usuario es su correo, que la cuenta muestra como nombre (D61(2)).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "CARGO")
public class CargoJpa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CARGO")
    private Long id;

    @Column(name = "ID_MOTO", nullable = false)
    private Long idMoto;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    private TipoDeCargo tipo;

    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    @Column(name = "VALOR", nullable = false, precision = 9, scale = 0)
    private BigDecimal valor;

    @Column(name = "FECHA_ANULACION")
    private LocalDateTime fechaAnulacion;

    @Column(name = "ANULADO_POR")
    private String anuladoPor;

    @Column(name = "MOTIVO_ANULACION", length = 200)
    private String motivoAnulacion;
}

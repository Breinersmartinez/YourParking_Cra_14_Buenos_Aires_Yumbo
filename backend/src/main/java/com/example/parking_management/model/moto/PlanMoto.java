package com.example.parking_management.model.moto;

import com.example.parking_management.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Un plan de la moto desde una fecha (D53(5)). En el plan mensual, el día de DESDE es el día de pago (RN-02, D53(6)).
// Se anula un cambio que todavía no rige o un plan que se corrige: con fecha y usuario, sin borrar la fila
// (D53(14), D54(1), RN-10).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "PLAN_MOTO")
public class PlanMoto extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PLAN_MOTO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_MOTO", nullable = false)
    private Moto moto;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    private TipoPlan tipo;

    @Column(name = "DESDE", nullable = false)
    private LocalDate desde;

    @Column(name = "FECHA_ANULACION")
    private LocalDateTime fechaAnulacion;

    @Column(name = "ANULADO_POR")
    private String anuladoPor;
}

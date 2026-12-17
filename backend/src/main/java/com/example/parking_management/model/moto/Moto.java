package com.example.parking_management.model.moto;

import com.example.parking_management.audit.Auditable;
import com.example.parking_management.model.cliente.Cliente;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Moto de un cliente, con id propio y placa opcional (RF-02, D2). Su plan se guarda como historia en PlanMoto
// (D53(5)); la baja se marca con la fecha (RF-04).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "MOTO")
public class Moto extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MOTO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_CLIENTE", nullable = false)
    private Cliente cliente;

    @Column(name = "PLACA", length = 6)
    private String placa;

    @Column(name = "DESCRIPCION", length = 80)
    private String descripcion;

    @Column(name = "FECHA_BAJA")
    private LocalDate fechaBaja;

    @OneToMany(mappedBy = "moto", cascade = CascadeType.PERSIST)
    @OrderBy("desde, id")
    private List<PlanMoto> planes = new ArrayList<>();
}

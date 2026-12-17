package com.example.parking_management.model.cliente;

import com.example.parking_management.audit.Auditable;
import com.example.parking_management.model.moto.Moto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Vecino o cliente por días, sin inicio de sesión y sin cédula (RF-01, D1, D53(9)). La baja se marca con la fecha y
// nunca se borra la fila (RF-04, RN-10).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "CLIENTE")
public class Cliente extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CLIENTE")
    private Long id;

    @Column(name = "ALIAS", nullable = false, length = 80)
    private String alias;

    @Column(name = "TELEFONO", length = 10)
    private String telefono;

    @Column(name = "NOTA", length = 500)
    private String nota;

    @Column(name = "FECHA_BAJA")
    private LocalDate fechaBaja;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<Moto> motos = new ArrayList<>();
}

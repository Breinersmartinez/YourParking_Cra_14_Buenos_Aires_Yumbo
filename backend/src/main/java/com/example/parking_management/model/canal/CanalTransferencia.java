package com.example.parking_management.model.canal;

import com.example.parking_management.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Canal opcional de una transferencia, como Nequi o Bancolombia (RF-28, RN-12, D19). El método de pago no vive aquí:
// es fijo. Se desactiva y nunca se borra, porque el pago de BSM-30 apunta a esta fila (RN-10, D59(2)).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "CANAL_TRANSFERENCIA")
public class CanalTransferencia extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CANAL")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 40)
    private String nombre;

    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;
}

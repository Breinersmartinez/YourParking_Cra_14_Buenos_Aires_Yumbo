package com.example.parking_management.model.receptor;

import com.example.parking_management.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Persona de la familia que recibe el dinero de un pago; no es un usuario de la app (RF-27, D14). Se desactiva y
// nunca se borra, porque el pago de BSM-30 apunta a esta fila (RN-10, D59(2)).
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "RECEPTOR")
public class Receptor extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RECEPTOR")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 40)
    private String nombre;

    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;
}

package com.example.parking_management.model.negocio;

import com.example.parking_management.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// La única fila de la Configuración del negocio (RF-37). La base solo admite ID = 1 (V2), así que se edita y nunca se
// crea.
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "NEGOCIO")
public class Negocio extends Auditable {

    public static final int ID_UNICO = 1;

    @Id
    @Column(name = "ID")
    private Integer id;

    @Column(name = "NOMBRE", nullable = false, length = 80)
    private String nombre;

    // El mismo número sirve para WhatsApp y Nequi (D50(2)).
    @Column(name = "WHATSAPP", length = 10)
    private String whatsapp;

    @Column(name = "DIRECCION", length = 160)
    private String direccion;

    // D58(8): «Usar la app desde el». Sin valor no se genera ningún cargo. No viaja en la respuesta pública (CS-11).
    @Column(name = "CUENTA_DESDE")
    private LocalDate cuentaDesde;

    // RF-38, D62(5): una deuda de N días o menos es POR_COBRAR y una de más, ATRASADO. De 1 a 30, con 5 de V9; se
    // edita en Configuración en BSM-33.
    @Column(name = "UMBRAL_ATRASO", nullable = false)
    private Short umbralAtraso;
}

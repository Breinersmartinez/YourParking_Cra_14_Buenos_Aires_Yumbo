package com.example.parking_management.dto.negocioDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

// CS-11: lo único que sale por la ruta pública; sin auditoría ni datos de usuarios.
@Data
@AllArgsConstructor
public class NegocioResponse {
    private String nombre;
    private String whatsapp;
    private String direccion;
}

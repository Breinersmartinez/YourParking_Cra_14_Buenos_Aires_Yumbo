package com.example.parking_management.dto.vehicleDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequest {
    @NotBlank
    @Size(max = 255)
    private String plate;

    @Size(max = 255)
    private String typeVehicle;

    @Size(max = 255)
    private String brandVehicle;

    @Size(max = 255)
    private String colorVehicle;

    @Size(max = 255)
    private String propertyCard;

    private LocalDateTime entryDate; // Fecha de entrada
    private LocalDateTime departureDate;
    private Integer ownerIdCard;
}

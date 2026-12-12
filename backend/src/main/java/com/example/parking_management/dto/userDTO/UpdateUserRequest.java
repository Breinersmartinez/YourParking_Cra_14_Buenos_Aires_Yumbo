package com.example.parking_management.dto.userDTO;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import com.example.parking_management.model.user.enums.IdentificationType;
import com.example.parking_management.model.user.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    private Integer idCard;
    private IdentificationType identificationType;

    @Size(max = 255)
    private String firstName;

    @Size(max = 255)
    private String lastName;

    @Email
    @Size(max = 255)
    private String email;

    // Opcional: solo viene cuando se cambia la clave.
    @Size(min = 8, max = 72)
    private String password;

    @Size(max = 255)
    private String phoneNumber;

    @Size(max = 255)
    private String direction;

    private Role role;
    private Boolean active;
}
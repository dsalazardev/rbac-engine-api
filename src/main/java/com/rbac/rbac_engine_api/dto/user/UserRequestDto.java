package com.rbac.rbac_engine_api.dto.user;

import com.rbac.rbac_engine_api.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

    @NotBlank(message = "El primer nombre es obligatorio")
    @Size(max = 50, message = "El primer nombre no puede exceder 50 caracteres")
    private String firstName;

    @Size(max = 50, message = "El segundo nombre no puede exceder 50 caracteres")
    private String secondName;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(max = 50, message = "El primer apellido no puede exceder 50 caracteres")
    private String firstLastName;

    @Size(max = 50, message = "El segundo apellido no puede exceder 50 caracteres")
    private String secondLastName;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Debe proporcionar un formato de correo electrónico válido")
    private String email;

    private Integer cellPhone;

    private String address;

    private Integer landline;

    @NotBlank(message = "El tipo de documento es obligatorio")
    private String idType;

    @NotBlank(message = "El número de documento es obligatorio")
    private String idNumber;

    @NotNull(message = "El ID del rol es obligatorio")
    private Long idRol;

    public User toEntity() {
        User user = new User();
        user.setFirstName(this.firstName);
        user.setSecondName(this.secondName);
        user.setFirstLastName(this.firstLastName);
        user.setSecondLastName(this.secondLastName);
        user.setEmail(this.email != null ? this.email.trim().toLowerCase() : null);
        user.setCellPhone(this.cellPhone);
        user.setAddress(this.address);
        user.setLandline(this.landline);
        user.setIdType(this.idType);
        user.setIdNumber(this.idNumber);
        return user;
    }
}
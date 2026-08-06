package com.rbac.rbac_engine_api.dto.user;

import com.rbac.rbac_engine_api.dto.rol.RolResponseDto;
import com.rbac.rbac_engine_api.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long idUser;
    private String firstName;
    private String secondName;
    private String firstLastName;
    private String secondLastName;
    private String email;
    private Integer cellPhone;
    private String address;
    private Integer landline;
    private String idType;
    private String idNumber;

    private RolResponseDto rol;

    public static UserResponseDto fromEntity(User user) {
        if (user == null) return null;

        return new UserResponseDto(
                user.getIdUser(),
                user.getFirstName(),
                user.getSecondName(),
                user.getFirstLastName(),
                user.getSecondLastName(),
                user.getEmail(),
                user.getCellPhone(),
                user.getAddress(),
                user.getLandline(),
                user.getIdType(),
                user.getIdNumber(),
                RolResponseDto.fromEntity(user.getRol())
        );
    }
}
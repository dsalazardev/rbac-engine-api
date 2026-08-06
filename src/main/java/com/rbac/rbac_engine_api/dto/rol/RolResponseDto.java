package com.rbac.rbac_engine_api.dto.rol;

import com.rbac.rbac_engine_api.model.Rol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolResponseDto {

    private Long idRol;
    private String name;
    private String description;

    public static RolResponseDto fromEntity(Rol rol) {
        if (rol == null) return null;
        return new RolResponseDto(
                rol.getIdRol(),
                rol.getName(),
                rol.getDescription()
        );
    }
}
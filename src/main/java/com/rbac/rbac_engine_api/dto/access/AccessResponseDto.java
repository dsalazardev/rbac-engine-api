package com.rbac.rbac_engine_api.dto.access;

import com.rbac.rbac_engine_api.dto.permission.PermissionResponseDto;
import com.rbac.rbac_engine_api.dto.rol.RolResponseDto;
import com.rbac.rbac_engine_api.model.Access;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessResponseDto {

    private Long idAccess;
    private RolResponseDto rol;
    private PermissionResponseDto permission;

    public static AccessResponseDto fromEntity(Access access) {
        if (access == null) return null;
        return new AccessResponseDto(
                access.getIdAccess(),
                RolResponseDto.fromEntity(access.getRol()),
                PermissionResponseDto.fromEntity(access.getPermission())
        );
    }
}

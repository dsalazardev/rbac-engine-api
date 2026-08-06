package com.rbac.rbac_engine_api.dto.permission;

import com.rbac.rbac_engine_api.model.Permission;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponseDto {

    private Long idPermission;
    private String name;
    private String url;
    private String method;
    private String module;
    private String description;

    public static PermissionResponseDto fromEntity(Permission permission) {
        if (permission == null) return null;
        return new PermissionResponseDto(
                permission.getIdPermission(),
                permission.getName(),
                permission.getUrl(),
                permission.getMethod(),
                permission.getModule(),
                permission.getDescription()
        );
    }
}

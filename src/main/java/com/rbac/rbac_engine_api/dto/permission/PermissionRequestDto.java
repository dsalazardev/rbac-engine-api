package com.rbac.rbac_engine_api.dto.permission;

import com.rbac.rbac_engine_api.model.Permission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionRequestDto {

    @NotBlank(message = "El nombre del permiso es obligatorio")
    @Size(max = 100, message = "El nombre del permiso no puede exceder 100 caracteres")
    private String name;

    @NotBlank(message = "La URL es obligatoria")
    @Size(max = 255, message = "La URL no puede exceder 255 caracteres")
    private String url;

    @NotBlank(message = "El método HTTP es obligatorio")
    private String method;

    @Size(max = 100, message = "El módulo no puede exceder 100 caracteres")
    private String module;

    @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
    private String description;

    public Permission toEntity() {
        Permission permission = new Permission();
        permission.setName(this.name != null ? this.name.trim() : null);
        permission.setUrl(this.url != null ? this.url.trim() : null);
        permission.setMethod(this.method != null ? this.method.trim().toUpperCase() : null);
        permission.setModule(this.module);
        permission.setDescription(this.description);
        return permission;
    }
}

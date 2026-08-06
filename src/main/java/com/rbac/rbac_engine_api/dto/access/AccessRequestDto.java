package com.rbac.rbac_engine_api.dto.access;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessRequestDto {

    @NotNull(message = "El ID del rol es obligatorio")
    private Long idRol;

    @NotNull(message = "El ID del permiso es obligatorio")
    private Long idPermission;
}

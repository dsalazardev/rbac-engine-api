package com.rbac.rbac_engine_api.dto.rol;

import com.rbac.rbac_engine_api.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolRequestDto {

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre del rol debe tener entre 2 y 50 caracteres")
    private String name;

    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String description;

    public Rol toEntity() {
        Rol rol = new Rol();
        rol.setName(this.name != null ? this.name.trim().toUpperCase() : null);
        rol.setDescription(this.description);
        return rol;
    }
}
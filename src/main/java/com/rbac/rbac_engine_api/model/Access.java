package com.rbac.rbac_engine_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "access")
@ToString(exclude = {"rol", "permission"})
@EqualsAndHashCode(exclude = {"rol", "permission"})
public class Access {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_access")
    private Long idAccess;

    // Relación con Rol (guarda id_rol en la tabla access)
    @ManyToOne
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    // Relación con Permission (guarda id_permission en la tabla access)
    @ManyToOne
    @JoinColumn(name = "id_permission", nullable = false)
    private Permission permission;

    public Access(){

    }

    public Access (Rol rol, Permission permission){
        this.rol = rol;
        this.permission = permission;
    }

    public Long getIdAccess() {
        return idAccess;
    }

    public void setIdAccess(Long idAccess) {
        this.idAccess = idAccess;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }
}

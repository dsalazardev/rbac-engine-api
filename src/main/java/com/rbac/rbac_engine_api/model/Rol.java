package com.rbac.rbac_engine_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "roles")
@ToString(exclude = {"users", "access"})
@EqualsAndHashCode(exclude = {"users", "access"})
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long idRol;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    // Relación de 1 Rol a Muchos Usuarios (un rol puede pertenecer a varios usuarios)
    @OneToMany(mappedBy = "rol")
    private List<User> users = new ArrayList<>();

    // Relación de 1 Rol a Muchos Registros de Acceso (un rol posee múltiples accesos)
    @OneToMany(mappedBy = "rol", cascade = CascadeType.ALL)
    private List<Access> access = new ArrayList<>();

    public Rol () {
    }

    public Rol (String name, String description){
        this.name = name;
        this.description = description;
    }

    public Long getIdRol() {
        return idRol;
    }

    public void setIdRol(Long idRol) {
        this.idRol = idRol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public List<Access> getAccess() {
        return access;
    }

    public void setAccess(List<Access> access) {
        this.access = access;
    }
}

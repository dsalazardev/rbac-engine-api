package com.rbac.rbac_engine_api.repository;

import com.rbac.rbac_engine_api.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    // 1. Buscar un rol por su nombre único (ej: "ADMIN", "CLIENTE")
    Optional<Rol> findByName(String name);

    // 2. Verificar si un rol ya existe por su nombre (útil para no duplicar al crear uno nuevo)
    boolean existsByName(String name);

}

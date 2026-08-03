package com.rbac.rbac_engine_api.repository;

import com.rbac.rbac_engine_api.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    // 1. Buscar un permiso exacto según la ruta y el método HTTP (Ej: "/api/users" y "GET")
    Optional<Permission> findByUrlAndMethod(String url, String method);

    // 2. Verificar si un permiso ya existe para evitar duplicados al registrar endpoints
    boolean existsByUrlAndMethod(String url, String method);

    // 3. Obtener la lista de permisos agrupados por módulo (Ej: "USUARIOS", "REPORTES", "VENTAS")
    List<Permission> findByModule(String module);
}

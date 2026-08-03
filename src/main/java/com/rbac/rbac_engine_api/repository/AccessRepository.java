package com.rbac.rbac_engine_api.repository;

import com.rbac.rbac_engine_api.model.Access;
import com.rbac.rbac_engine_api.model.Permission;
import com.rbac.rbac_engine_api.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessRepository extends JpaRepository<Access, Long> {

    // 1. Obtener todos los registros de acceso pertenecientes a un Rol (por el ID del rol)
    List<Access> findByRolIdRol(Long idRol);

    // 2. Obtener todos los registros donde se esté usando un Permiso específico
    List<Access> findByPermissionIdPermission(Long idPermission);

    // 3. Buscar el registro de acceso exacto combinando Rol y Permiso
    Optional<Access> findByRolAndPermission(Rol rol, Permission permission);

    // 4. Verificar si un Rol ya tiene asignado un Permiso por sus IDs (retorna true o false)
    boolean existsByRolIdRolAndPermissionIdPermission(Long idRol, Long idPermission);

    // 5. Eliminar la vinculación de un Permiso a un Rol por sus IDs
    void deleteByRolIdRolAndPermissionIdPermission(Long idRol, Long idPermission);
}

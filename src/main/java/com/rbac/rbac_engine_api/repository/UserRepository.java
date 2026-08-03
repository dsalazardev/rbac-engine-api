package com.rbac.rbac_engine_api.repository;

import com.rbac.rbac_engine_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. Buscar un usuario por su correo electrónico
    Optional<User> findByEmail(String email);

    // 2. Verificar si un correo ya existe (retorna true o false)
    boolean existsByEmail(String email);

    // 3. Buscar un usuario por su número de identificación
    Optional<User> findByIdNumber(String idNumber);

    // 4. Verificar si un número de documento ya existe
    boolean existsByIdNumber(String idNumber);

}

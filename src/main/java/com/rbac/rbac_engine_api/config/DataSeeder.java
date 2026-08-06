package com.rbac.rbac_engine_api.config;

import com.rbac.rbac_engine_api.model.Access;
import com.rbac.rbac_engine_api.model.Permission;
import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.model.User;
import com.rbac.rbac_engine_api.repository.AccessRepository;
import com.rbac.rbac_engine_api.repository.PermissionRepository;
import com.rbac.rbac_engine_api.repository.RolRepository;
import com.rbac.rbac_engine_api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final PermissionRepository permissionRepository;
    private final AccessRepository accessRepository;
    private final UserRepository userRepository;

    public DataSeeder(RolRepository rolRepository, PermissionRepository permissionRepository,
                      AccessRepository accessRepository, UserRepository userRepository) {
        this.rolRepository = rolRepository;
        this.permissionRepository = permissionRepository;
        this.accessRepository = accessRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Rol adminRol = rolRepository.findByName("ADMIN")
                .orElseGet(() -> rolRepository.save(new Rol("ADMIN", "Rol con acceso total al sistema")));
        Rol userRol = rolRepository.findByName("USER")
                .orElseGet(() -> rolRepository.save(new Rol("USER", "Rol estándar con acceso limitado")));

        Permission dashboard = findOrCreatePermission("Dashboard", "/api/resources/dashboard", "GET", "RECURSOS",
                "Ver el tablero de recursos");
        Permission reports = findOrCreatePermission("Reportes", "/api/resources/reports", "GET", "RECURSOS",
                "Ver reportes del sistema");
        Permission adminTasks = findOrCreatePermission("Tareas administrativas", "/api/resources/admin-tasks", "POST",
                "ADMIN", "Ejecutar tareas administrativas");
        Permission listUsers = findOrCreatePermission("Listar usuarios", "/api/users", "GET", "USUARIOS",
                "Consultar el listado de usuarios");

        Permission allGet = findOrCreatePermission("Acceso total GET", "/api/**", "GET", "SISTEMA",
                "Permite todas las peticiones GET bajo /api");
        Permission allPost = findOrCreatePermission("Acceso total POST", "/api/**", "POST", "SISTEMA",
                "Permite todas las peticiones POST bajo /api");
        Permission allPut = findOrCreatePermission("Acceso total PUT", "/api/**", "PUT", "SISTEMA",
                "Permite todas las peticiones PUT bajo /api");
        Permission allDelete = findOrCreatePermission("Acceso total DELETE", "/api/**", "DELETE", "SISTEMA",
                "Permite todas las peticiones DELETE bajo /api");

        assignIfMissing(adminRol, List.of(dashboard, reports, adminTasks, listUsers, allGet, allPost, allPut, allDelete));
        assignIfMissing(userRol, List.of(dashboard));

        if (!userRepository.existsByEmail("admin@rbac.com")) {
            userRepository.save(buildUser("Admin", "Sistema", "admin@rbac.com", "1000000001", adminRol));
        }
        if (!userRepository.existsByEmail("user@rbac.com")) {
            userRepository.save(buildUser("Usuario", "Estándar", "user@rbac.com", "1000000002", userRol));
        }
    }

    private Permission findOrCreatePermission(String name, String url, String method, String module,
                                              String description) {
        return permissionRepository.findByUrlAndMethod(url, method)
                .orElseGet(() -> permissionRepository.save(new Permission(name, url, method, module, description)));
    }

    private void assignIfMissing(Rol rol, List<Permission> permissions) {
        for (Permission permission : permissions) {
            if (!accessRepository.existsByRolIdRolAndPermissionIdPermission(rol.getIdRol(), permission.getIdPermission())) {
                accessRepository.save(new Access(rol, permission));
            }
        }
    }

    private User buildUser(String firstName, String lastName, String email, String idNumber, Rol rol) {
        User user = new User(firstName, null, lastName, null, email, null, null, null, "CC", idNumber);
        user.setRol(rol);
        return user;
    }
}

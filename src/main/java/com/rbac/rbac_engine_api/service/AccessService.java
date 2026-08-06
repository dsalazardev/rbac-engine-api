package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.dto.access.AccessRequestDto;
import com.rbac.rbac_engine_api.dto.access.AccessResponseDto;
import com.rbac.rbac_engine_api.exception.BusinessRuleException;
import com.rbac.rbac_engine_api.exception.DuplicateResourceException;
import com.rbac.rbac_engine_api.exception.ResourceNotFoundException;
import com.rbac.rbac_engine_api.interceptor.PermissionCache;
import com.rbac.rbac_engine_api.model.Access;
import com.rbac.rbac_engine_api.model.Permission;
import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.repository.AccessRepository;
import com.rbac.rbac_engine_api.repository.PermissionRepository;
import com.rbac.rbac_engine_api.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccessService {

    private final AccessRepository accessRepository;
    private final RolRepository rolRepository;
    private final PermissionRepository permissionRepository;
    private final PermissionCache permissionCache;

    public AccessService(AccessRepository accessRepository, RolRepository rolRepository,
                         PermissionRepository permissionRepository, PermissionCache permissionCache) {
        this.accessRepository = accessRepository;
        this.rolRepository = rolRepository;
        this.permissionRepository = permissionRepository;
        this.permissionCache = permissionCache;
    }

    @Transactional(readOnly = true)
    public List<AccessResponseDto> findByRol(Long idRol) {
        if (!rolRepository.existsById(idRol)) {
            throw new ResourceNotFoundException("Rol no encontrado con el ID: " + idRol);
        }
        return accessRepository.findByRolIdRol(idRol)
                .stream()
                .map(AccessResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccessResponseDto assign(AccessRequestDto requestDto) {
        Rol rol = rolRepository.findById(requestDto.getIdRol())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con el ID: " + requestDto.getIdRol()));

        Permission permission = permissionRepository.findById(requestDto.getIdPermission())
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con el ID: " + requestDto.getIdPermission()));

        if (accessRepository.existsByRolIdRolAndPermissionIdPermission(rol.getIdRol(), permission.getIdPermission())) {
            throw new DuplicateResourceException("El rol '" + rol.getName() + "' ya tiene asignado el permiso '" +
                    permission.getName() + "'.");
        }

        Access access = new Access(rol, permission);
        Access savedAccess = accessRepository.save(access);

        permissionCache.invalidateRole(rol.getIdRol());

        return AccessResponseDto.fromEntity(savedAccess);
    }

    @Transactional
    public void revoke(Long idRol, Long idPermission) {
        if (!accessRepository.existsByRolIdRolAndPermissionIdPermission(idRol, idPermission)) {
            throw new BusinessRuleException("El rol con ID " + idRol + " no tiene asignado el permiso con ID " +
                    idPermission + ".");
        }
        accessRepository.deleteByRolIdRolAndPermissionIdPermission(idRol, idPermission);
        permissionCache.invalidateRole(idRol);
    }
}

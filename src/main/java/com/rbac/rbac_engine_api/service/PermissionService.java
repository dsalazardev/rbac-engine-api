package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.dto.permission.PermissionRequestDto;
import com.rbac.rbac_engine_api.dto.permission.PermissionResponseDto;
import com.rbac.rbac_engine_api.exception.DuplicateResourceException;
import com.rbac.rbac_engine_api.exception.ResourceNotFoundException;
import com.rbac.rbac_engine_api.model.Permission;
import com.rbac.rbac_engine_api.repository.PermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Transactional(readOnly = true)
    public List<PermissionResponseDto> findAll() {
        return permissionRepository.findAll()
                .stream()
                .map(PermissionResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PermissionResponseDto findById(Long idPermission) {
        return PermissionResponseDto.fromEntity(findEntityById(idPermission));
    }

    @Transactional
    public PermissionResponseDto createPermission(PermissionRequestDto requestDto) {
        Permission permission = requestDto.toEntity();

        if (permissionRepository.existsByUrlAndMethod(permission.getUrl(), permission.getMethod())) {
            throw new DuplicateResourceException("Ya existe un permiso con URL '" + permission.getUrl() +
                    "' y método " + permission.getMethod() + ".");
        }

        Permission savedPermission = permissionRepository.save(permission);
        return PermissionResponseDto.fromEntity(savedPermission);
    }

    @Transactional
    public PermissionResponseDto updatePermission(Long idPermission, PermissionRequestDto requestDto) {
        Permission existingPermission = findEntityById(idPermission);

        String url = requestDto.getUrl().trim();
        String method = requestDto.getMethod().trim().toUpperCase();

        if ((!existingPermission.getUrl().equals(url) || !existingPermission.getMethod().equals(method)) &&
                permissionRepository.existsByUrlAndMethod(url, method)) {
            throw new DuplicateResourceException("Ya existe un permiso con URL '" + url + "' y método " + method + ".");
        }

        existingPermission.setName(requestDto.getName().trim());
        existingPermission.setUrl(url);
        existingPermission.setMethod(method);
        existingPermission.setModule(requestDto.getModule());
        existingPermission.setDescription(requestDto.getDescription());

        Permission updatedPermission = permissionRepository.save(existingPermission);
        return PermissionResponseDto.fromEntity(updatedPermission);
    }

    @Transactional
    public void deletePermission(Long idPermission) {
        if (!permissionRepository.existsById(idPermission)) {
            throw new ResourceNotFoundException("No se puede eliminar. El permiso con ID " + idPermission + " no existe.");
        }
        permissionRepository.deleteById(idPermission);
    }

    private Permission findEntityById(Long idPermission) {
        return permissionRepository.findById(idPermission)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con el ID: " + idPermission));
    }
}

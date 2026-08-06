package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.dto.rol.RolRequestDto;
import com.rbac.rbac_engine_api.dto.rol.RolResponseDto;
import com.rbac.rbac_engine_api.exception.BusinessRuleException;
import com.rbac.rbac_engine_api.exception.DuplicateResourceException;
import com.rbac.rbac_engine_api.exception.ResourceNotFoundException;
import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<RolResponseDto> findAll() {
        return rolRepository.findAll()
                .stream()
                .map(RolResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RolResponseDto findById(Long idRol) {
        return RolResponseDto.fromEntity(findEntityById(idRol));
    }

    @Transactional(readOnly = true)
    public RolResponseDto findByName(String name) {
        Rol rol = rolRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con el nombre: " + name));
        return RolResponseDto.fromEntity(rol);
    }

    @Transactional
    public RolResponseDto createRol(RolRequestDto requestDto) {
        String normalizedName = requestDto.getName().trim().toUpperCase();

        if (rolRepository.existsByName(normalizedName)) {
            throw new DuplicateResourceException("Ya existe un rol registrado con el nombre: " + normalizedName);
        }

        Rol rol = requestDto.toEntity();
        Rol savedRol = rolRepository.save(rol);
        return RolResponseDto.fromEntity(savedRol);
    }

    @Transactional
    public RolResponseDto updateRol(Long idRol, RolRequestDto requestDto) {
        Rol existingRol = findEntityById(idRol);

        String normalizedName = requestDto.getName().trim().toUpperCase();

        if (!existingRol.getName().equalsIgnoreCase(normalizedName) &&
                rolRepository.existsByName(normalizedName)) {
            throw new DuplicateResourceException("El nombre de rol '" + normalizedName + "' ya está ocupado.");
        }

        existingRol.setName(normalizedName);
        existingRol.setDescription(requestDto.getDescription());

        Rol updatedRol = rolRepository.save(existingRol);
        return RolResponseDto.fromEntity(updatedRol);
    }

    @Transactional
    public void deleteRol(Long idRol) {
        Rol rol = findEntityById(idRol);

        if (rol.getUsers() != null && !rol.getUsers().isEmpty()) {
            throw new BusinessRuleException("No se puede eliminar el rol '" + rol.getName() +
                    "' porque tiene " + rol.getUsers().size() + " usuario(s) asignado(s).");
        }

        rolRepository.deleteById(idRol);
    }

    private Rol findEntityById(Long idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con el ID: " + idRol));
    }
}

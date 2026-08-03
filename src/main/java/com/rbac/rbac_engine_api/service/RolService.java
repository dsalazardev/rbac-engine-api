package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> findAll() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Rol findById(Long idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con el ID: " + idRol));
    }

    @Transactional(readOnly = true)
    public Rol findByName(String name) {
        return rolRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con el nombre: " + name));
    }

    @Transactional
    public Rol createRol(Rol rol) {
        if (rolRepository.existsByName(rol.getName())) {
            throw new RuntimeException("Ya existe un rol registrado con el nombre: " + rol.getName());
        }

        return rolRepository.save(rol);
    }

    @Transactional
    public Rol updateRol(Long idRol, Rol rolDetails) {
        Rol existingRol = findById(idRol);

        if (!existingRol.getName().equalsIgnoreCase(rolDetails.getName()) &&
                rolRepository.existsByName(rolDetails.getName())) {
            throw new RuntimeException("El nombre de rol '" + rolDetails.getName() + "' ya está ocupado.");
        }

        existingRol.setName(rolDetails.getName());
        existingRol.setDescription(rolDetails.getDescription());

        return rolRepository.save(existingRol);
    }

    @Transactional
    public void deleteRol(Long idRol) {
        Rol rol = findById(idRol);

        if (rol.getUsers() != null && !rol.getUsers().isEmpty()) {
            throw new RuntimeException("No se puede eliminar el rol '" + rol.getName() +
                    "' porque tiene " + rol.getUsers().size() + " usuario(s) asignado(s).");
        }

        rolRepository.deleteById(idRol);
    }
}
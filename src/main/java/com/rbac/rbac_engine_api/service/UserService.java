package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.dto.user.UserRequestDto;
import com.rbac.rbac_engine_api.dto.user.UserResponseDto;
import com.rbac.rbac_engine_api.exception.DuplicateResourceException;
import com.rbac.rbac_engine_api.exception.ResourceNotFoundException;
import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.model.User;
import com.rbac.rbac_engine_api.repository.RolRepository;
import com.rbac.rbac_engine_api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RolRepository rolRepository;

    public UserService(UserRepository userRepository, RolRepository rolRepository) {
        this.userRepository = userRepository;
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDto findById(Long idUser) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el ID: " + idUser));
        return UserResponseDto.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el correo: " + email));
        return UserResponseDto.fromEntity(user);
    }

    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {
        String normalizedEmail = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Ya existe un usuario con el correo: " + normalizedEmail);
        }

        Rol rol = rolRepository.findById(requestDto.getIdRol())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con el ID: " + requestDto.getIdRol()));

        User user = requestDto.toEntity();
        user.setRol(rol);

        User savedUser = userRepository.save(user);
        return UserResponseDto.fromEntity(savedUser);
    }

    @Transactional
    public UserResponseDto updateUser(Long idUser, UserRequestDto requestDto) {
        User existingUser = userRepository.findById(idUser)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el ID: " + idUser));

        String normalizedEmail = requestDto.getEmail().trim().toLowerCase();

        if (!existingUser.getEmail().equalsIgnoreCase(normalizedEmail) &&
                userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("El correo " + normalizedEmail + " ya está en uso.");
        }

        existingUser.setFirstName(requestDto.getFirstName());
        existingUser.setSecondName(requestDto.getSecondName());
        existingUser.setFirstLastName(requestDto.getFirstLastName());
        existingUser.setSecondLastName(requestDto.getSecondLastName());
        existingUser.setEmail(normalizedEmail);
        existingUser.setCellPhone(requestDto.getCellPhone());
        existingUser.setAddress(requestDto.getAddress());
        existingUser.setLandline(requestDto.getLandline());
        existingUser.setIdType(requestDto.getIdType());
        existingUser.setIdNumber(requestDto.getIdNumber());

        if (!existingUser.getRol().getIdRol().equals(requestDto.getIdRol())) {
            Rol newRol = rolRepository.findById(requestDto.getIdRol())
                    .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con el ID: " + requestDto.getIdRol()));
            existingUser.setRol(newRol);
        }

        User updatedUser = userRepository.save(existingUser);
        return UserResponseDto.fromEntity(updatedUser);
    }

    @Transactional
    public void deleteUser(Long idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new ResourceNotFoundException("No se puede eliminar. El usuario con ID " + idUser + " no existe.");
        }
        userRepository.deleteById(idUser);
    }
}

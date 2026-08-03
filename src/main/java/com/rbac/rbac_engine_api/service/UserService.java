package com.rbac.rbac_engine_api.service;

import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.model.User;
import com.rbac.rbac_engine_api.repository.RolRepository;
import com.rbac.rbac_engine_api.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RolRepository rolRepository;

    public UserService(UserRepository userRepository, RolRepository rolRepository) {
        this.userRepository = userRepository;
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(long idUser) {
        return  userRepository.findById(idUser)
                .orElseThrow(() -> new RuntimeException("User with id " + idUser + " not found"));
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).
                orElseThrow(()->new RuntimeException("User with email " + email + " not found"));
    }

    @Transactional
    public User createUser (User user, Long idRol){

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("El correo " + user.getEmail() + " ya se encuentra registrado.");
        }

        if (user.getIdNumber() != null && userRepository.existsByIdNumber(user.getIdNumber())) {
            throw new RuntimeException("El documento " + user.getIdNumber() + " ya se encuentra registrado.");
        }

        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RuntimeException("El Rol con ID " + idRol + " no existe."));

        user.setRol(rol);

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long idUser, User userDetails, Long idRol) {
        User existingUser = findById(idUser);

        if (!existingUser.getEmail().equals(userDetails.getEmail()) &&
                userRepository.existsByEmail(userDetails.getEmail())) {
            throw new RuntimeException("El correo " + userDetails.getEmail() + " ya está registrado por otro usuario.");
        }

        existingUser.setFirstName(userDetails.getFirstName());
        existingUser.setSecondName(userDetails.getSecondName());
        existingUser.setFirstLastName(userDetails.getFirstLastName());
        existingUser.setSecondLastName(userDetails.getSecondLastName());
        existingUser.setEmail(userDetails.getEmail());
        existingUser.setCellPhone(userDetails.getCellPhone());
        existingUser.setAddress(userDetails.getAddress());
        existingUser.setLandline(userDetails.getLandline());
        existingUser.setIdType(userDetails.getIdType());
        existingUser.setIdNumber(userDetails.getIdNumber());

        if (idRol != null) {
            Rol newRol = rolRepository.findById(idRol)
                    .orElseThrow(() -> new RuntimeException("El Rol con ID " + idRol + " no existe."));
            existingUser.setRol(newRol);
        }

        return userRepository.save(existingUser);
    }

    @Transactional
    public void deleteUser(Long idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RuntimeException("No se puede eliminar. El usuario con ID " + idUser + " no existe.");
        }
        userRepository.deleteById(idUser);
    }
}

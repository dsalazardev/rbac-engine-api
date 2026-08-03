package com.rbac.rbac_engine_api.controller;

import com.rbac.rbac_engine_api.model.Rol;
import com.rbac.rbac_engine_api.service.RolService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @GetMapping
    public ResponseEntity<List<Rol>> getAllRoles() {
        List<Rol> roles = rolService.findAll();
        return ResponseEntity.ok(roles); // Retorna 200 OK con la lista en JSON
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rol> getRolById(@PathVariable("id") Long idRol) {
        Rol rol = rolService.findById(idRol);
        return ResponseEntity.ok(rol); // Retorna 200 OK con el objeto JSON
    }

    @PostMapping
    public ResponseEntity<Rol> createRol(@RequestBody Rol rol) {
        Rol newRol = rolService.createRol(rol);
        return new ResponseEntity<>(newRol, HttpStatus.CREATED); // Retorna 201 CREATED
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rol> updateRol(@PathVariable("id") Long idRol, @RequestBody Rol rolDetails) {
        Rol updatedRol = rolService.updateRol(idRol, rolDetails);
        return ResponseEntity.ok(updatedRol); // Retorna 200 OK
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRol(@PathVariable("id") Long idRol) {
        rolService.deleteRol(idRol);
        return ResponseEntity.noContent().build(); // Retorna 204 NO CONTENT (sin cuerpo)
    }
}
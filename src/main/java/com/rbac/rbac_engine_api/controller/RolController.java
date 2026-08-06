package com.rbac.rbac_engine_api.controller;

import com.rbac.rbac_engine_api.dto.rol.RolRequestDto;
import com.rbac.rbac_engine_api.dto.rol.RolResponseDto;
import com.rbac.rbac_engine_api.service.RolService;
import jakarta.validation.Valid;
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
    public ResponseEntity<List<RolResponseDto>> getAllRoles() {
        return ResponseEntity.ok(rolService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDto> getRolById(@PathVariable("id") Long idRol) {
        return ResponseEntity.ok(rolService.findById(idRol));
    }

    @PostMapping
    public ResponseEntity<RolResponseDto> createRol(@Valid @RequestBody RolRequestDto requestDto) {
        RolResponseDto newRol = rolService.createRol(requestDto);
        return new ResponseEntity<>(newRol, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDto> updateRol(@PathVariable("id") Long idRol,
                                                    @Valid @RequestBody RolRequestDto requestDto) {
        RolResponseDto updatedRol = rolService.updateRol(idRol, requestDto);
        return ResponseEntity.ok(updatedRol);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRol(@PathVariable("id") Long idRol) {
        rolService.deleteRol(idRol);
        return ResponseEntity.noContent().build();
    }
}

package com.rbac.rbac_engine_api.controller;

import com.rbac.rbac_engine_api.dto.permission.PermissionRequestDto;
import com.rbac.rbac_engine_api.dto.permission.PermissionResponseDto;
import com.rbac.rbac_engine_api.service.PermissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    public ResponseEntity<List<PermissionResponseDto>> getAllPermissions() {
        return ResponseEntity.ok(permissionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermissionResponseDto> getPermissionById(@PathVariable("id") Long idPermission) {
        return ResponseEntity.ok(permissionService.findById(idPermission));
    }

    @PostMapping
    public ResponseEntity<PermissionResponseDto> createPermission(@Valid @RequestBody PermissionRequestDto requestDto) {
        PermissionResponseDto newPermission = permissionService.createPermission(requestDto);
        return new ResponseEntity<>(newPermission, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PermissionResponseDto> updatePermission(@PathVariable("id") Long idPermission,
                                                                  @Valid @RequestBody PermissionRequestDto requestDto) {
        PermissionResponseDto updatedPermission = permissionService.updatePermission(idPermission, requestDto);
        return ResponseEntity.ok(updatedPermission);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable("id") Long idPermission) {
        permissionService.deletePermission(idPermission);
        return ResponseEntity.noContent().build();
    }
}

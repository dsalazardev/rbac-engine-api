package com.rbac.rbac_engine_api.controller;

import com.rbac.rbac_engine_api.dto.access.AccessRequestDto;
import com.rbac.rbac_engine_api.dto.access.AccessResponseDto;
import com.rbac.rbac_engine_api.service.AccessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/access")
public class AccessController {

    private final AccessService accessService;

    public AccessController(AccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/rol/{idRol}")
    public ResponseEntity<List<AccessResponseDto>> getAccessByRol(@PathVariable("idRol") Long idRol) {
        return ResponseEntity.ok(accessService.findByRol(idRol));
    }

    @PostMapping
    public ResponseEntity<AccessResponseDto> assignAccess(@Valid @RequestBody AccessRequestDto requestDto) {
        AccessResponseDto newAccess = accessService.assign(requestDto);
        return new ResponseEntity<>(newAccess, HttpStatus.CREATED);
    }

    @DeleteMapping("/{idRol}/{idPermission}")
    public ResponseEntity<Void> revokeAccess(@PathVariable("idRol") Long idRol,
                                             @PathVariable("idPermission") Long idPermission) {
        accessService.revoke(idRol, idPermission);
        return ResponseEntity.noContent().build();
    }
}

package com.rbac.rbac_engine_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
public class ProtectedResourceController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", "DASHBOARD");
        data.put("summary", Map.of("activeUsers", 128, "pendingRequests", 7, "alerts", 2));
        return ResponseEntity.ok(data);
    }

    @GetMapping("/reports")
    public ResponseEntity<Map<String, Object>> getReports() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", "REPORTS");
        data.put("reports", java.util.List.of("ventas-2026-07.csv", "usuarios-activos.csv"));
        return ResponseEntity.ok(data);
    }

    @PostMapping("/admin-tasks")
    public ResponseEntity<Map<String, Object>> executeAdminTask() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", "ADMIN_TASKS");
        data.put("result", "Tarea administrativa ejecutada correctamente");
        return ResponseEntity.ok(data);
    }
}

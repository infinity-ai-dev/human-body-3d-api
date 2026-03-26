package com.lidfe.body3d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller para health check da API
 */
@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "Endpoints de saúde da API")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check", description = "Verifica se a API está online")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("service", "LIDFE Human Body 3D API");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }
}



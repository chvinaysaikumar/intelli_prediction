package com.intellipredict.controller;

import com.intellipredict.service.MLServiceClient;
import com.intellipredict.service.VertexAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Controller
 * System health checks and service status
 */
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class HealthController {

    private final MLServiceClient mlServiceClient;
    private final VertexAIService vertexAIService;

    /**
     * Overall system health check
     * GET /api/v1/health
     */
    @GetMapping
    public ResponseEntity<SystemHealth> getSystemHealth() {
        log.info("Performing system health check");

        boolean mlServiceHealthy = mlServiceClient.isMLServiceHealthy();
        boolean vertexAIHealthy = vertexAIService.isVertexAIAvailable();

        String overallStatus = (mlServiceHealthy && vertexAIHealthy) ? "HEALTHY" : "DEGRADED";

        Map<String, ServiceStatus> services = new HashMap<>();

        services.put("backend", ServiceStatus.builder()
                .status("UP")
                .message("Spring Boot backend is running")
                .build());

        services.put("mlService", ServiceStatus.builder()
                .status(mlServiceHealthy ? "UP" : "DOWN")
                .message(mlServiceHealthy ? "FastAPI ML service is responsive" : "FastAPI ML service is unavailable")
                .build());

        services.put("vertexAI", ServiceStatus.builder()
                .status(vertexAIHealthy ? "UP" : "DOWN")
                .message(vertexAIHealthy ? "Vertex AI is accessible" : "Vertex AI is unavailable")
                .build());

        SystemHealth health = SystemHealth.builder()
                .status(overallStatus)
                .timestamp(LocalDateTime.now())
                .services(services)
                .build();

        return ResponseEntity.ok(health);
    }

    /**
     * ML Service specific health
     * GET /api/v1/health/ml-service
     */
    @GetMapping("/ml-service")
    public ResponseEntity<ServiceHealth> getMLServiceHealth() {
        boolean isHealthy = mlServiceClient.isMLServiceHealthy();

        return ResponseEntity.ok(ServiceHealth.builder()
                .service("ML Service (FastAPI)")
                .status(isHealthy ? "UP" : "DOWN")
                .timestamp(LocalDateTime.now())
                .build());
    }

    /**
     * Vertex AI specific health
     * GET /api/v1/health/vertex-ai
     */
    @GetMapping("/vertex-ai")
    public ResponseEntity<ServiceHealth> getVertexAIHealth() {
        boolean isHealthy = vertexAIService.isVertexAIAvailable();

        return ResponseEntity.ok(ServiceHealth.builder()
                .service("Vertex AI")
                .status(isHealthy ? "UP" : "DOWN")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class SystemHealth {
        private String status;
        private LocalDateTime timestamp;
        private Map<String, ServiceStatus> services;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class ServiceStatus {
        private String status;
        private String message;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class ServiceHealth {
        private String service;
        private String status;
        private LocalDateTime timestamp;
    }
}


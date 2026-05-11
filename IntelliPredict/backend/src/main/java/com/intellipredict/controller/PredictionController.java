package com.intellipredict.controller;

import com.intellipredict.dto.PredictionRequest;
import com.intellipredict.dto.PredictionResponse;
import com.intellipredict.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Prediction Controller
 * Main endpoint for comprehensive machine health predictions
 */
@RestController
@RequestMapping("/api/v1/predictions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PredictionService predictionService;

    /**
     * Get comprehensive prediction for a machine
     * Combines Vertex AI (failure prediction), RUL, and Anomaly Detection
     *
     * POST /api/v1/predictions
     */
    @PostMapping
    public ResponseEntity<PredictionResponse> getPrediction(
            @Valid @RequestBody PredictionRequest request) {

        log.info("Received prediction request for machine: {}", request.getMachineId());

        try {
            PredictionResponse response = predictionService.getPrediction(request);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Prediction failed for machine: " + request.getMachineId(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    /**
     * Health check endpoint
     * GET /api/v1/predictions/health
     */
    @GetMapping("/health")
    public ResponseEntity<HealthStatus> healthCheck() {
        return ResponseEntity.ok(HealthStatus.builder()
                .status("UP")
                .service("Prediction Controller")
                .timestamp(java.time.LocalDateTime.now())
                .build());
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class HealthStatus {
        private String status;
        private String service;
        private java.time.LocalDateTime timestamp;
    }
}


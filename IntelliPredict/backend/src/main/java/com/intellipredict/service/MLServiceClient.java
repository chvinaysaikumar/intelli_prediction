package com.intellipredict.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellipredict.model.SensorData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * ML Service Client
 * Communicates with FastAPI ML microservice for RUL and Anomaly predictions
 */
@Service
@Slf4j
public class MLServiceClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.ml-service.url}")
    private String mlServiceUrl;

    public MLServiceClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Helper method to map machine ID to a number
     */
    private double mapMachineIdToDouble(String machineId) {
        if ("MACHINE-001".equals(machineId)) {
            return 101.0;
        } else if ("MACHINE-002".equals(machineId)) {
            return 102.0; // Example
        } else {
            return 101.0; // Default
        }
    }

    /**
     * Helper method to create the 9-FEATURE payload for the ML service.
     */
    private Map<String, Object> createMLPayload(String machineId, SensorData sensorData) {
        // This payload must contain exactly 9 features.
        Map<String, Object> payload = new HashMap<>();

        // Feature 1: machine_id (as a number)
        payload.put("machine_id", mapMachineIdToDouble(machineId));

        // --- DATE IS NOW REMOVED ---
        // payload.put("date", sensorData.getDate());

        // Features 2-9: The 8 sensor values
        payload.put("sensor_temp", sensorData.getSensorTemp());
        payload.put("sensor_vibration", sensorData.getSensorVibration());
        payload.put("sensor_pressure", sensorData.getSensorPressure());
        payload.put("sensor_humidity", sensorData.getSensorHumidity());
        payload.put("sensor_current", sensorData.getSensorCurrent());
        payload.put("sensor_rotational_speed", sensorData.getSensorRotationalSpeed());
        payload.put("sensor_torque", sensorData.getSensorTorque());
        payload.put("sensor_wear_level", sensorData.getSensorWearLevel());

        return payload; // This map now correctly has 9 features
    }


    /**
     * Predict Remaining Useful Life
     * (No changes to this method body, it now uses the correct 9-feature payload)
     */
    public RULResponse predictRUL(String machineId, SensorData sensorData) {
        try {
            String url = mlServiceUrl + "/predict/rul";
            Map<String, Object> payload = createMLPayload(machineId, sensorData);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            log.info("Calling ML Service for RUL prediction: {}", url);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                return RULResponse.builder()
                        .remainingUsefulLifeDays(jsonNode.get("remaining_useful_life_days").asDouble())
                        .confidence(jsonNode.get("confidence").asText())
                        .status(jsonNode.get("status").asText())
                        .message(jsonNode.has("message") ? jsonNode.get("message").asText() : null)
                        .build();
            } else {
                log.error("ML Service returned error status: {}", response.getStatusCode());
                throw new RuntimeException("ML Service RUL prediction failed");
            }
        } catch (RestClientException e) {
            log.error("Failed to connect to ML Service for RUL prediction", e);
            throw new RuntimeException("ML Service unavailable: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error processing RUL prediction", e);
            throw new RuntimeException("RUL prediction failed: " + e.getMessage());
        }
    }

    /**
     * Detect Anomaly
     * (No changes to this method body, it now uses the correct 9-feature payload)
     */
    public AnomalyResponse detectAnomaly(String machineId, SensorData sensorData) {
        try {
            String url = mlServiceUrl + "/predict/anomaly";
            Map<String, Object> payload = createMLPayload(machineId, sensorData);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            log.info("Calling ML Service for anomaly detection: {}", url);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                return AnomalyResponse.builder()
                        .isAnomaly(jsonNode.get("is_anomaly").asBoolean())
                        .anomalyScore(jsonNode.get("anomaly_score").asDouble())
                        .severity(jsonNode.get("severity").asText())
                        .status(jsonNode.get("status").asText())
                        .message(jsonNode.has("message") ? jsonNode.get("message").asText() : null)
                        .build();
            } else {
                log.error("ML Service returned error status: {}", response.getStatusCode());
                throw new RuntimeException("ML Service anomaly detection failed");
            }
        } catch (RestClientException e) {
            log.error("Failed to connect to ML Service for anomaly detection", e);
            throw new RuntimeException("ML Service unavailable: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error processing anomaly detection", e);
            throw new RuntimeException("Anomaly detection failed: " + e.getMessage());
        }
    }

    /**
     * Get combined predictions (RUL + Anomaly)
     * (No changes to this method body, it now uses the correct 9-feature payload)
     */
    public CombinedMLResponse getCombinedPredictions(String machineId, SensorData sensorData) {
        try {
            String url = mlServiceUrl + "/predict/combined";
            Map<String, Object> payload = createMLPayload(machineId, sensorData);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            log.info("Calling ML Service for combined predictions: {}", url);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                JsonNode rulNode = jsonNode.get("rul");
                JsonNode anomalyNode = jsonNode.get("anomaly");

                RULResponse rulResponse = RULResponse.builder()
                        .remainingUsefulLifeDays(rulNode.get("remaining_useful_life_days").asDouble())
                        .confidence(rulNode.get("confidence").asText())
                        .status(rulNode.get("status").asText())
                        .build();

                AnomalyResponse anomalyResponse = AnomalyResponse.builder()
                        .isAnomaly(anomalyNode.get("is_anomaly").asBoolean())
                        .anomalyScore(anomalyNode.get("anomaly_score").asDouble())
                        .severity(anomalyNode.get("severity").asText())
                        .status(anomalyNode.get("status").asText())
                        .build();

                return CombinedMLResponse.builder()
                        .rul(rulResponse)
                        .anomaly(anomalyResponse)
                        .status(jsonNode.get("status").asText())
                        .build();
            } else {
                log.error("ML Service returned error status: {}", response.getStatusCode());
                throw new RuntimeException("ML Service combined prediction failed");
            }

        } catch (RestClientException e) {
            log.error("Failed to connect to ML Service for combined predictions", e);
            throw new RuntimeException("ML Service unavailable: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error processing combined predictions", e);
            throw new RuntimeException("Combined prediction failed: " + e.getMessage());
        }
    }

    /**
     * Check ML Service health
     */
    public boolean isMLServiceHealthy() {
        // ... (this method is fine, no change needed) ...
        try {
            String url = mlServiceUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.warn("ML Service health check failed", e);
            return false;
        }
    }

    // Response DTOs
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class RULResponse {
        private Double remainingUsefulLifeDays;
        private String confidence;
        private String status;
        private String message;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AnomalyResponse {
        private Boolean isAnomaly;
        private Double anomalyScore;
        private String severity;
        private String status;
        private String message;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CombinedMLResponse {
        private RULResponse rul;
        private AnomalyResponse anomaly;
        private String status;
    }
}
package com.intellipredict.service;

import com.google.cloud.aiplatform.v1.*;
import com.google.protobuf.Struct;
import com.google.protobuf.Value;
import com.intellipredict.model.SensorData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
;

/**
 * Vertex AI Service
 * Handles communication with Google Cloud Vertex AI for failure prediction
 */
@Service
@Slf4j
public class VertexAIService {

    @org.springframework.beans.factory.annotation.Value("${app.vertex-ai.project-id}")
    private String projectId;

    @org.springframework.beans.factory.annotation.Value("${app.vertex-ai.location}")
    private String location;

    @org.springframework.beans.factory.annotation.Value("${app.vertex-ai.endpoint-id}")
    private String endpointId;

    /**
     * Predict if machine will fail in next 7 days
     */
    public VertexAIPrediction predictFailure(SensorData sensorData) {
        try {
            // Initialize prediction service client
            PredictionServiceSettings settings = PredictionServiceSettings.newBuilder()
                    .setEndpoint(String.format("%s-aiplatform.googleapis.com:443", location))
                    .build();

            try (PredictionServiceClient predictionServiceClient =
                         PredictionServiceClient.create(settings)) {

                // Build endpoint name
                String endpoint = EndpointName.of(projectId, location, endpointId).toString();

                // --- 1. Map Application ID to AI Model ID ---
                String aiMachineId;
                if ("MACHINE-001".equals(sensorData.getMachineId())) {
                    aiMachineId = "101.0";
                } else if ("MACHINE-002".equals(sensorData.getMachineId())) {
                    aiMachineId = "102.0"; // Example
                } else {
                    aiMachineId = "101.0"; // Default
                }

                // --- 2. Build the Payload with CORRECT types ---
                Struct.Builder structBuilder = Struct.newBuilder()
                        // Send 'machine_id' and 'date' as STRINGS
                        .putFields("machine_id", Value.newBuilder().setStringValue(aiMachineId).build())
                        .putFields("date", Value.newBuilder().setStringValue(sensorData.getDate()).build())

                        // --- FIX: Send all sensor values as NUMBERS ---
                        .putFields("sensor_temp", Value.newBuilder().setNumberValue(sensorData.getSensorTemp()).build())
                        .putFields("sensor_vibration", Value.newBuilder().setNumberValue(sensorData.getSensorVibration()).build())
                        .putFields("sensor_pressure", Value.newBuilder().setNumberValue(sensorData.getSensorPressure()).build())
                        .putFields("sensor_humidity", Value.newBuilder().setNumberValue(sensorData.getSensorHumidity()).build())
                        .putFields("sensor_current", Value.newBuilder().setNumberValue(sensorData.getSensorCurrent()).build())
                        .putFields("sensor_rotational_speed", Value.newBuilder().setNumberValue(sensorData.getSensorRotationalSpeed()).build())
                        .putFields("sensor_torque", Value.newBuilder().setNumberValue(sensorData.getSensorTorque()).build())
                        .putFields("sensor_wear_level", Value.newBuilder().setNumberValue(sensorData.getSensorWearLevel()).build());


                Value instance = Value.newBuilder().setStructValue(structBuilder.build()).build();
                List<Value> instances = new ArrayList<>();
                instances.add(instance);

                log.info("📤 Sending prediction request to Vertex AI endpoint: {}", endpoint);

                PredictResponse response = predictionServiceClient.predict(endpoint, instances, Value.newBuilder().build());

                // ... (rest of your parsing logic is correct) ...
                if (!response.getPredictionsList().isEmpty()) {
                    Value prediction = response.getPredictions(0);

                    if (!prediction.getStructValue().getFieldsMap().containsKey("classes")
                            || !prediction.getStructValue().getFieldsMap().containsKey("scores")) {
                        throw new RuntimeException("Vertex AI response missing required keys: classes/scores");
                    }

                    Value classesValue = prediction.getStructValue().getFieldsOrThrow("classes");
                    Value scoresValue = prediction.getStructValue().getFieldsOrThrow("scores");

                    String predictedClass = classesValue.getListValue().getValues(0).getStringValue();
                    double failureProbability = scoresValue.getListValue().getValues(1).getNumberValue();

                    boolean willFail = "1".equals(predictedClass) || failureProbability > 0.5;

                    String confidence;
                    if (failureProbability > 0.8 || failureProbability < 0.2) {
                        confidence = "High";
                    } else if (failureProbability > 0.6 || failureProbability < 0.4) {
                        confidence = "Medium";
                    } else {
                        confidence = "Low";
                    }

                    log.info("✅ Vertex AI Prediction - Will Fail: {}, Probability: {}%, Confidence: {}",
                            willFail, String.format("%.2f", failureProbability * 100), confidence);

                    return VertexAIPrediction.builder()
                            .willFailIn7Days(willFail)
                            .failureProbability(failureProbability)
                            .confidence(confidence)
                            .build();
                } else {
                    throw new RuntimeException("No predictions returned from Vertex AI");
                }
            }

        } catch (IOException e) {
            log.error("❌ Failed to initialize Vertex AI client", e);
            return getFallbackPrediction(sensorData);
        } catch (Exception e) {
            log.error("⚠️ Error during Vertex AI prediction", e);
            return getFallbackPrediction(sensorData);
        }
    }

    /**
     * Fallback prediction when Vertex AI is unavailable
     */
    private VertexAIPrediction getFallbackPrediction(SensorData sensorData) {
        // ... (This method is fine, no changes) ...
        log.warn("⚠️ Using fallback prediction logic (Vertex AI unavailable)");

        boolean highRisk = false;
        double riskScore = 0.0;

        if (sensorData.getSensorTemp() > 200) {
            riskScore += 0.25;
            highRisk = true;
        }
        if (sensorData.getSensorVibration() > 25) {
            riskScore += 0.25;
            highRisk = true;
        }
        if (sensorData.getSensorWearLevel() > 5) {
            riskScore += 0.3;
            highRisk = true;
        }
        if (sensorData.getSensorTorque() > 200) {
            riskScore += 0.2;
            highRisk = true;
        }

        riskScore = Math.min(riskScore, 1.0);

        return VertexAIPrediction.builder()
                .willFailIn7Days(highRisk && riskScore > 0.5)
                .failureProbability(riskScore)
                .confidence(riskScore > 0.7 ? "Medium" : "Low")
                .build();
    }

    /**
     * Check Vertex AI service availability
     */
    public boolean isVertexAIAvailable() {
        // ... (This method is fine, no changes) ...
        try {
            PredictionServiceSettings settings = PredictionServiceSettings.newBuilder()
                    .setEndpoint(String.format("%s-aiplatform.googleapis.com:443", location))
                    .build();

            try (PredictionServiceClient client = PredictionServiceClient.create(settings)) {
                return true;
            }
        } catch (Exception e) {
            log.warn("⚠️ Vertex AI availability check failed", e);
            return false;
        }
    }

    // Response DTO
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class VertexAIPrediction {
        private Boolean willFailIn7Days;
        private Double failureProbability;
        private String confidence;
    }
}
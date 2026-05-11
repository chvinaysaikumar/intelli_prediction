package com.intellipredict.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Unified Prediction Response
 * Combines all prediction results
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponse {

    private String machineId;

    private LocalDateTime timestamp;

    // Vertex AI Prediction
    private VertexAIPrediction vertexPrediction;

    // RUL Prediction
    private RULPrediction rulPrediction;

    // Anomaly Detection
    private AnomalyDetection anomalyDetection;

    // Overall Assessment
    private String overallStatus;

    private String recommendation;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VertexAIPrediction {
        private Boolean willFailIn7Days;
        private Double failureProbability;
        private String confidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RULPrediction {
        private Double remainingUsefulLifeDays;
        private String confidence;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnomalyDetection {
        private Boolean isAnomaly;
        private Double anomalyScore;
        private String severity;
        private String status;
    }
}

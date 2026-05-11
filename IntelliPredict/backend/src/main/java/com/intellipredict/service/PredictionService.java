package com.intellipredict.service;

import com.intellipredict.dto.PredictionRequest;
import com.intellipredict.dto.PredictionResponse;
import com.intellipredict.model.Machine;
import com.intellipredict.model.PredictionRecord;
import com.intellipredict.model.SensorData; // <-- Make sure SensorData is imported
import com.intellipredict.repository.MachineRepository;
import com.intellipredict.repository.PredictionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Main Prediction Service
 * Orchestrates all prediction services and combines results
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PredictionService {

    private final VertexAIService vertexAIService;
    private final MLServiceClient mlServiceClient;
    private final MachineRepository machineRepository;
    private final PredictionRecordRepository predictionRecordRepository;

    /**
     * Get comprehensive prediction for a machine
     */
    @Transactional
    public PredictionResponse getPrediction(PredictionRequest request) {
        log.info("Starting comprehensive prediction for machine: {}", request.getMachineId());

        // Validate machine exists
        Machine machine = machineRepository.findByMachineId(request.getMachineId())
                .orElseThrow(() -> new RuntimeException("Machine not found: " + request.getMachineId()));

        // --- ADD THIS LINE ---
        // Get the machineId and sensorData from the request
        String machineId = request.getMachineId();
        SensorData sensorData = request.getSensorData();

        // --- THIS LINE IS REQUIRED TO FIX THE SENSORDATA BUG ---
        // Pass the machineId into the sensorData object so it can be used
        // by the toVertexAIJsonString() method.
        sensorData.setMachineId(machineId);

        try {
            // 1. Get Vertex AI prediction (7-day failure)
            log.info("Calling Vertex AI for failure prediction...");

            // --- THIS CALL IS NOW CORRECT ---
            VertexAIService.VertexAIPrediction vertexPrediction =
                    vertexAIService.predictFailure(sensorData); // This now has the machineId inside it

            // 2. Get ML Service predictions (RUL + Anomaly)
            log.info("Calling ML Service for RUL and anomaly detection...");

            // --- THIS CALL IS NOW CORRECT ---
            // Pass both the machineId and sensorData
            MLServiceClient.CombinedMLResponse mlResponse =
                    mlServiceClient.getCombinedPredictions(machineId, sensorData);

            // 3. Build unified response
            PredictionResponse response = PredictionResponse.builder()
                    .machineId(machineId) // Use the variable
                    .timestamp(LocalDateTime.now())
                    .vertexPrediction(PredictionResponse.VertexAIPrediction.builder()
                            .willFailIn7Days(vertexPrediction.getWillFailIn7Days())
                            .failureProbability(vertexPrediction.getFailureProbability())
                            .confidence(vertexPrediction.getConfidence())
                            .build())
                    .rulPrediction(PredictionResponse.RULPrediction.builder()
                            .remainingUsefulLifeDays(mlResponse.getRul().getRemainingUsefulLifeDays())
                            // --- FIX #1: mlHACK corrected to mlResponse ---
                            .confidence(mlResponse.getRul().getConfidence())
                            .status(mlResponse.getRul().getStatus())
                            .build())
                    .anomalyDetection(PredictionResponse.AnomalyDetection.builder()
                            .isAnomaly(mlResponse.getAnomaly().getIsAnomaly())
                            .anomalyScore(mlResponse.getAnomaly().getAnomalyScore())
                            .severity(mlResponse.getAnomaly().getSeverity())
                            .status(mlResponse.getAnomaly().getStatus())
                            .build())
                    .build();

            // 4. Determine overall status and recommendation
            String overallStatus = determineOverallStatus(response);
            String recommendation = generateRecommendation(response);

            response.setOverallStatus(overallStatus);
            response.setRecommendation(recommendation);

            // 5. Save prediction record
            savePredictionRecord(machine, request, response);

            // 6. Update machine status
            updateMachineStatus(machine, overallStatus);

            log.info("Prediction completed successfully for machine: {}", machineId);

            return response;

        } catch (Exception e) {
            log.error("Error during prediction for machine: " + machineId, e);
            throw new RuntimeException("Prediction failed: " + e.getMessage());
        }
    }

    /**
     * Determine overall machine status
     */
    private String determineOverallStatus(PredictionResponse response) {
        // ... (This method is correct, no changes) ...
        // Priority: Anomaly > Vertex Failure > RUL
        if (response.getAnomalyDetection().getIsAnomaly()) {
            if ("Critical".equals(response.getAnomalyDetection().getSeverity())) {
                return "CRITICAL";
            } else {
                return "WARNING";
            }
        }
        if (response.getVertexPrediction().getWillFailIn7Days()) {
            return "CRITICAL";
        }
        if (response.getRulPrediction().getRemainingUsefulLifeDays() < 3) {
            return "WARNING";
        }
        if (response.getRulPrediction().getRemainingUsefulLifeDays() < 7) {
            return "ATTENTION";
        }
        return "OPERATIONAL";
    }

    /**
     * Generate actionable recommendation
     */
    private String generateRecommendation(PredictionResponse response) {
        // ... (This method is correct, no changes) ...
        StringBuilder recommendation = new StringBuilder();
        if (response.getAnomalyDetection().getIsAnomaly()) {
            if ("Critical".equals(response.getAnomalyDetection().getSeverity())) {
                recommendation.append("⚠️ CRITICAL: Immediate inspection required. Abnormal sensor patterns detected. ");
            } else {
                recommendation.append("⚠️ WARNING: Unusual sensor readings detected. Schedule inspection soon. ");
            }
        }
        if (response.getVertexPrediction().getWillFailIn7Days()) {
            recommendation.append(String.format("🔴 High failure risk (%.1f%% probability) within 7 days. Schedule maintenance immediately. ",
                    response.getVertexPrediction().getFailureProbability() * 100));
        }
        double rulDays = response.getRulPrediction().getRemainingUsefulLifeDays();
        if (rulDays < 2) {
            recommendation.append("🔴 Machine nearing end of life (").append(String.format("%.1f days", rulDays))
                    .append("). Plan replacement or major maintenance. ");
        } else if (rulDays < 5) {
            recommendation.append("🟡 Limited remaining life (").append(String.format("%.1f days", rulDays))
                    .append("). Prepare for maintenance. ");
        } else if (rulDays < 10) {
            recommendation.append("🟢 Monitor closely. Estimated ").append(String.format("%.1f days", rulDays))
                    .append(" of remaining life. ");
        } else {
            recommendation.append("✅ Machine operating normally. Continue routine monitoring. ");
        }
        return recommendation.toString().trim();
    }

    /**
     * Save prediction record to database
     */
    private void savePredictionRecord(Machine machine, PredictionRequest request,
                                      PredictionResponse response) {

        // --- This method is correct ---

        SensorData sensorData = request.getSensorData(); // Get the nested object
        LocalDate sensorInputDate = LocalDate.parse(sensorData.getDate());

        PredictionRecord record = PredictionRecord.builder()
                .machine(machine)
                .sensorDate(sensorInputDate)
                .sensorTemp(sensorData.getSensorTemp())
                // --- FIX #2: getSensorVBibration corrected to getSensorVibration ---
                .sensorVibration(sensorData.getSensorVibration())
                .sensorPressure(sensorData.getSensorPressure())
                .sensorHumidity(sensorData.getSensorHumidity())
                .sensorCurrent(sensorData.getSensorCurrent())
                .sensorRotationalSpeed(sensorData.getSensorRotationalSpeed())
                .sensorTorque(sensorData.getSensorTorque())
                .sensorWearLevel(sensorData.getSensorWearLevel())
                .willFailIn7Days(response.getVertexPrediction().getWillFailIn7Days())
                .failureProbability(response.getVertexPrediction().getFailureProbability())
                .remainingUsefulLifeDays(response.getRulPrediction().getRemainingUsefulLifeDays())
                .rulConfidence(response.getRulPrediction().getConfidence())
                .isAnomaly(response.getAnomalyDetection().getIsAnomaly())
                .anomalyScore(response.getAnomalyDetection().getAnomalyScore())
                .anomalySeverity(response.getAnomalyDetection().getSeverity())
                .build();

        predictionRecordRepository.save(record);
        log.debug("Prediction record saved for machine: {}", machine.getMachineId());
    }

    /**
     * Update machine status based on prediction
     */
    private void updateMachineStatus(Machine machine, String overallStatus) {
        // ... (This method is correct, no changes) ...
        Machine.MachineStatus newStatus;
        switch (overallStatus) {
            case "CRITICAL":
                newStatus = Machine.MachineStatus.CRITICAL;
                break;
            case "WARNING":
            case "ATTENTION":
                newStatus = Machine.MachineStatus.WARNING;
                break;
            case "OPERATIONAL":
                newStatus = Machine.MachineStatus.OPERATIONAL;
                break;
            default:
                newStatus = machine.getStatus();
        }
        if (!newStatus.equals(machine.getStatus())) {
            machine.setStatus(newStatus);
            machineRepository.save(machine);
            log.info("Machine {} status updated to: {}", machine.getMachineId(), newStatus);
        }
    }
}


package com.intellipredict.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Sensor Data Model (Frontend-Compatible)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorData {

    // This field will be set by the PredictionService
    private String machineId;

    private String date; // ISO format: yyyy-MM-dd
    private Double sensorTemp;
    private Double sensorVibration;
    private Double sensorPressure;
    private Double sensorHumidity;
    private Double sensorCurrent;
    private Double sensorRotationalSpeed;
    private Double sensorTorque;
    private Double sensorWearLevel;

    /**
     * Creates the correct JSON string for the Vertex AI model.
     * 1. Includes 'machine_id'.
     * 2. Formats ALL values as TEXT (strings).
     */
    public String toVertexAIJsonString() {

        // --- 1. Map Application ID to AI Model ID ---
        String aiMachineId;
        if ("MACHINE-001".equals(this.machineId)) {
            aiMachineId = "101.0";
        } else if ("MACHINE-002".equals(this.machineId)) {
            aiMachineId = "102.0"; // Example for another machine
        } else {
            aiMachineId = "101.0"; // Default
        }

        // --- 2. Build the JSON with all fields as strings ---
        return String.format(
                "{\"machine_id\": \"%s\", " +
                        "\"date\": \"%s\", " +
                        "\"sensor_temp\": \"%.7f\", " +
                        "\"sensor_vibration\": \"%.7f\", " +
                        "\"sensor_pressure\": \"%.7f\", " +
                        "\"sensor_humidity\": \"%.7f\", " +
                        "\"sensor_current\": \"%.7f\", " +
                        "\"sensor_rotational_speed\": \"%.7f\", " +
                        "\"sensor_torque\": \"%.7f\", " +
                        "\"sensor_wear_level\": \"%.7f\"}",
                aiMachineId,
                date,
                sensorTemp == null ? 0.0 : sensorTemp,
                sensorVibration == null ? 0.0 : sensorVibration,
                sensorPressure == null ? 0.0 : sensorPressure,
                sensorHumidity == null ? 0.0 : sensorHumidity,
                sensorCurrent == null ? 0.0 : sensorCurrent,
                sensorRotationalSpeed == null ? 0.0 : sensorRotationalSpeed,
                sensorTorque == null ? 0.0 : sensorTorque,
                sensorWearLevel == null ? 0.0 : sensorWearLevel
        );
    }
}
package com.intellipredict.dto;

import com.intellipredict.model.SensorData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Prediction Request DTO
 * Used by frontend to request predictions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequest {

    @NotBlank(message = "Machine ID is required")
    private String machineId;

    @NotNull(message = "Sensor data is required")
    @Valid
    private SensorData sensorData;
}

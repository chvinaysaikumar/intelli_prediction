package com.intellipredict.dto;

import com.intellipredict.model.PredictionRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRecordDTO {

    // Include only the fields your frontend chart needs
    private Long id;
    private LocalDate sensorDate;
    private LocalDateTime predictedAt;

    private Double sensorTemp;
    private Double sensorVibration;
    private Double sensorPressure;
    private Double sensorHumidity;
    private Double sensorCurrent;
    private Double sensorRotationalSpeed;
    private Double sensorTorque;
    private Double sensorWearLevel;

    private Boolean isAnomaly;
    private String anomalySeverity;
    private Double remainingUsefulLifeDays;
    private Boolean willFailIn7Days;

    // A helper method to convert an Entity to a DTO
    public static PredictionRecordDTO fromEntity(PredictionRecord entity) {
        return PredictionRecordDTO.builder()
                .id(entity.getId())
                .sensorDate(entity.getSensorDate())
                .predictedAt(entity.getPredictedAt())
                .sensorTemp(entity.getSensorTemp())
                .sensorVibration(entity.getSensorVibration())
                .sensorPressure(entity.getSensorPressure())
                .sensorHumidity(entity.getSensorHumidity())
                .sensorCurrent(entity.getSensorCurrent())
                .sensorRotationalSpeed(entity.getSensorRotationalSpeed())
                .sensorTorque(entity.getSensorTorque())
                .sensorWearLevel(entity.getSensorWearLevel())
                .isAnomaly(entity.getIsAnomaly())
                .anomalySeverity(entity.getAnomalySeverity())
                .remainingUsefulLifeDays(entity.getRemainingUsefulLifeDays())
                .willFailIn7Days(entity.getWillFailIn7Days())
                .build();
    }
}
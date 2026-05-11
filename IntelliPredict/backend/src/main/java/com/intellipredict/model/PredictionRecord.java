package com.intellipredict.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate; // <-- IMPORT THIS
import java.time.LocalDateTime;

/**
 * Prediction Record Entity
 * Stores historical predictions for analysis and model retraining
 */
@Entity
@Table(name = "prediction_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    // --- THIS IS THE NEW FIELD YOU MUST ADD ---
    // It maps to the 'sensor_date' column from init.sql
    @Column(name = "sensor_date", nullable = false)
    private LocalDate sensorDate;

    // Sensor readings
    @Column(nullable = false)
    private Double sensorTemp;

    @Column(nullable = false)
    private Double sensorVibration;

    // ... all your other sensor fields ...
    @Column(nullable = false)
    private Double sensorPressure;

    @Column(nullable = false)
    private Double sensorHumidity;

    @Column(nullable = false)
    private Double sensorCurrent;

    @Column(nullable = false)
    private Double sensorRotationalSpeed;

    @Column(nullable = false)
    private Double sensorTorque;

    @Column(nullable = false)
    private Double sensorWearLevel;

    // ... all your other prediction fields ...
    private Boolean willFailIn7Days;

    private Double failureProbability;

    private Double remainingUsefulLifeDays;

    private String rulConfidence;

    private Boolean isAnomaly;

    private Double anomalyScore;

    private String anomalySeverity;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime predictedAt;

    private Boolean actualFailureOccurred;

    private LocalDateTime actualFailureDate;
}

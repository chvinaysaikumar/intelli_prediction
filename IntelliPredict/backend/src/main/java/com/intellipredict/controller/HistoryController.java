package com.intellipredict.controller;

// --- IMPORT THE DTO ---
import com.intellipredict.dto.PredictionRecordDTO;
import com.intellipredict.model.PredictionRecord;
import com.intellipredict.repository.PredictionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
// --- IMPORT STREAM COLLECTORS ---
import java.util.stream.Collectors;

/**
 * History Controller
 * Retrieve historical prediction records
 */
@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class HistoryController {

    private final PredictionRecordRepository predictionRecordRepository;

    /**
     * Get prediction history for a specific machine
     * GET /api/v1/history/{machineId}
     */
    @GetMapping("/{machineId}")
    // --- FIX 1: Change return type to use the DTO ---
    public ResponseEntity<List<PredictionRecordDTO>> getMachineHistory(
            @PathVariable String machineId) {

        log.info("Fetching prediction history for machine: {}", machineId);

        // 1. Fetch the raw entities from the database
        List<PredictionRecord> history = predictionRecordRepository
                .findByMachine_MachineIdOrderByPredictedAtDesc(machineId);

        // 2. Convert the entities into DTOs
        List<PredictionRecordDTO> historyDTOs = history.stream()
                .map(PredictionRecordDTO::fromEntity)
                .collect(Collectors.toList());

        // 3. Return the list of DTOs
        return ResponseEntity.ok(historyDTOs);
    }

    /**
     * Get prediction history for a machine within a date range
     * GET /api/v1/history/{machineId}/range
     */
    @GetMapping("/{machineId}/range")
    // --- FIX 2: Change return type to use the DTO ---
    public ResponseEntity<List<PredictionRecordDTO>> getMachineHistoryByDateRange(
            @PathVariable String machineId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        log.info("Fetching prediction history for machine: {} from {} to {}",
                machineId, startDate, endDate);

        // 1. Fetch the raw entities
        List<PredictionRecord> history = predictionRecordRepository
                .findByMachineAndDateRange(machineId, startDate, endDate);

        // 2. Convert the entities into DTOs
        List<PredictionRecordDTO> historyDTOs = history.stream()
                .map(PredictionRecordDTO::fromEntity)
                .collect(Collectors.toList());

        // 3. Return the list of DTOs
        return ResponseEntity.ok(historyDTOs);
    }

    /**
     * Get anomaly count for a machine
     * GET /api/v1/history/{machineId}/anomalies/count
     * --- (This method is correct, no changes needed) ---
     */
    @GetMapping("/{machineId}/anomalies/count")
    public ResponseEntity<AnomalyCount> getAnomalyCount(@PathVariable String machineId) {
        log.info("Fetching anomaly count for machine: {}", machineId);

        Long count = predictionRecordRepository.countAnomaliesByMachine(machineId);

        return ResponseEntity.ok(AnomalyCount.builder()
                .machineId(machineId)
                .anomalyCount(count)
                .build());
    }

    /**
     * Get all prediction records (admin endpoint)
     * GET /api/v1/history
     */
    @GetMapping
    // --- FIX 3: Change return type to use the DTO ---
    public ResponseEntity<List<PredictionRecordDTO>> getAllPredictionRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        log.info("Fetching all prediction records (page: {}, size: {})", page, size);

        // 1. Fetch all records (Warning: Inefficient for large tables)
        List<PredictionRecord> records = predictionRecordRepository.findAll();

        // 2. Simple pagination
        int start = Math.min(page * size, records.size());
        int end = Math.min(start + size, records.size());
        List<PredictionRecord> pagedRecords = records.subList(start, end);

        // 3. Convert the paged entities into DTOs
        List<PredictionRecordDTO> dtos = pagedRecords.stream()
                .map(PredictionRecordDTO::fromEntity)
                .collect(Collectors.toList());

        // 4. Return the list of DTOs
        return ResponseEntity.ok(dtos);
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class AnomalyCount {
        private String machineId;
        private Long anomalyCount;
    }
}
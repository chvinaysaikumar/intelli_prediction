package com.intellipredict.repository;

import com.intellipredict.model.PredictionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Prediction Record Repository
 */
@Repository
public interface PredictionRecordRepository extends JpaRepository<PredictionRecord, Long> {

    List<PredictionRecord> findByMachine_MachineIdOrderByPredictedAtDesc(String machineId);

    @Query("SELECT pr FROM PredictionRecord pr WHERE pr.machine.machineId = :machineId " +
            "AND pr.predictedAt BETWEEN :startDate AND :endDate " +
            "ORDER BY pr.predictedAt DESC")
    List<PredictionRecord> findByMachineAndDateRange(
            @Param("machineId") String machineId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT COUNT(pr) FROM PredictionRecord pr WHERE pr.isAnomaly = true " +
            "AND pr.machine.machineId = :machineId")
    Long countAnomaliesByMachine(@Param("machineId") String machineId);
}
package com.intellipredict.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Machine Entity
 * Represents physical machines in the manufacturing facility
 */
@Entity
@Table(name = "machines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String machineId;

    @Column(nullable = false)
    private String machineName;

    @Column(nullable = false)
    private String machineType;

    private String location;

    private String manufacturer;

    private LocalDateTime installationDate;

    private LocalDateTime lastMaintenanceDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MachineStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum MachineStatus {
        OPERATIONAL,
        WARNING,
        CRITICAL,
        MAINTENANCE,
        OFFLINE
    }
}

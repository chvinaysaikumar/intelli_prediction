package com.intellipredict.service;

import com.intellipredict.model.Machine;
import com.intellipredict.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Machine Service
 * Handles machine CRUD operations
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    /**
     * Get all machines
     */
    public List<Machine> getAllMachines() {
        return machineRepository.findAll();
    }

    /**
     * Get machine by ID
     */
    public Machine getMachineById(String machineId) {
        return machineRepository.findByMachineId(machineId)
                .orElseThrow(() -> new RuntimeException("Machine not found: " + machineId));
    }

    /**
     * Create new machine
     */
    @Transactional
    public Machine createMachine(Machine machine) {
        if (machineRepository.existsByMachineId(machine.getMachineId())) {
            throw new RuntimeException("Machine already exists: " + machine.getMachineId());
        }

        if (machine.getStatus() == null) {
            machine.setStatus(Machine.MachineStatus.OPERATIONAL);
        }

        log.info("Creating new machine: {}", machine.getMachineId());
        return machineRepository.save(machine);
    }

    /**
     * Update machine
     */
    @Transactional
    public Machine updateMachine(String machineId, Machine updatedMachine) {
        Machine machine = getMachineById(machineId);

        if (updatedMachine.getMachineName() != null) {
            machine.setMachineName(updatedMachine.getMachineName());
        }
        if (updatedMachine.getMachineType() != null) {
            machine.setMachineType(updatedMachine.getMachineType());
        }
        if (updatedMachine.getLocation() != null) {
            machine.setLocation(updatedMachine.getLocation());
        }
        if (updatedMachine.getStatus() != null) {
            machine.setStatus(updatedMachine.getStatus());
        }
        if (updatedMachine.getLastMaintenanceDate() != null) {
            machine.setLastMaintenanceDate(updatedMachine.getLastMaintenanceDate());
        }

        log.info("Updating machine: {}", machineId);
        return machineRepository.save(machine);
    }

    /**
     * Delete machine
     */
    @Transactional
    public void deleteMachine(String machineId) {
        Machine machine = getMachineById(machineId);
        machineRepository.delete(machine);
        log.info("Deleted machine: {}", machineId);
    }
}


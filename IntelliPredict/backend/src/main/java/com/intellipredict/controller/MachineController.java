package com.intellipredict.controller;

import com.intellipredict.model.Machine;
import com.intellipredict.service.MachineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Machine Controller
 * CRUD operations for machines
 */
@RestController
@RequestMapping("/api/v1/machines")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MachineController {

    private final MachineService machineService;

    /**
     * Get all machines
     * GET /api/v1/machines
     */
    @GetMapping
    public ResponseEntity<List<Machine>> getAllMachines() {
        log.info("Fetching all machines");
        List<Machine> machines = machineService.getAllMachines();
        return ResponseEntity.ok(machines);
    }

    /**
     * Get machine by ID
     * GET /api/v1/machines/{machineId}
     */
    @GetMapping("/{machineId}")
    public ResponseEntity<Machine> getMachineById(@PathVariable String machineId) {
        log.info("Fetching machine: {}", machineId);

        try {
            Machine machine = machineService.getMachineById(machineId);
            return ResponseEntity.ok(machine);
        } catch (RuntimeException e) {
            log.error("Machine not found: {}", machineId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Create new machine
     * POST /api/v1/machines
     */
    @PostMapping
    public ResponseEntity<Machine> createMachine(@Valid @RequestBody Machine machine) {
        log.info("Creating new machine: {}", machine.getMachineId());

        try {
            Machine createdMachine = machineService.createMachine(machine);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMachine);
        } catch (RuntimeException e) {
            log.error("Failed to create machine: {}", machine.getMachineId(), e);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    /**
     * Update machine
     * PUT /api/v1/machines/{machineId}
     */
    @PutMapping("/{machineId}")
    public ResponseEntity<Machine> updateMachine(
            @PathVariable String machineId,
            @Valid @RequestBody Machine machine) {

        log.info("Updating machine: {}", machineId);

        try {
            Machine updatedMachine = machineService.updateMachine(machineId, machine);
            return ResponseEntity.ok(updatedMachine);
        } catch (RuntimeException e) {
            log.error("Failed to update machine: {}", machineId, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete machine
     * DELETE /api/v1/machines/{machineId}
     */
    @DeleteMapping("/{machineId}")
    public ResponseEntity<Void> deleteMachine(@PathVariable String machineId) {
        log.info("Deleting machine: {}", machineId);

        try {
            machineService.deleteMachine(machineId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Failed to delete machine: {}", machineId, e);
            return ResponseEntity.notFound().build();
        }
    }
}


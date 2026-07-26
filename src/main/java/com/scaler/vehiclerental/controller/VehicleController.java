package com.scaler.vehiclerental.controller;

import com.scaler.vehiclerental.dto.VehicleRequestDTO;
import com.scaler.vehiclerental.dto.VehicleResponseDTO;
import com.scaler.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponseDTO addVehicle(@Valid @RequestBody VehicleRequestDTO vehicleRequestDTO) {
        log.info("Received request to add new vehicle");
        VehicleResponseDTO createdVehicle = vehicleService.addVehicle(vehicleRequestDTO);
        log.info("Successfully added new vehicle with id: {}", createdVehicle.getId());
        return createdVehicle;
    }

    @GetMapping
    public List<VehicleResponseDTO> getAllVehicles() {
        log.info("Received request to get all vehicles");
        List<VehicleResponseDTO> vehicles = vehicleService.getAllVehicles();
        log.info("Found {} vehicles", vehicles.size());
        return vehicles;
    }

    @GetMapping("/{id}")
    public VehicleResponseDTO getVehicleById(@PathVariable Long id) {
        log.info("Received request to get vehicle by id: {}", id);
        VehicleResponseDTO vehicle = vehicleService.getVehicleById(id);
        log.info("Found vehicle with id: {}", id);
        return vehicle;
    }

    @GetMapping("/available")
    public List<VehicleResponseDTO> getAvailableVehicles() {
        log.info("Received request to get all available vehicles");
        List<VehicleResponseDTO> vehicles = vehicleService.getAvailableVehicles();
        log.info("Found {} available vehicles", vehicles.size());
        return vehicles;
    }

    @PutMapping("/{id}")
    public VehicleResponseDTO updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequestDTO vehicleRequestDTO
    ) {
        log.info("Received request to update vehicle with id: {}", id);
        VehicleResponseDTO updatedVehicle = vehicleService.updateVehicle(id, vehicleRequestDTO);
        log.info("Successfully updated vehicle with id: {}", id);
        return updatedVehicle;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(@PathVariable Long id) {
        log.info("Received request to delete vehicle with id: {}", id);
        vehicleService.deleteVehicle(id);
        log.info("Successfully deleted vehicle with id: {}", id);
    }
}

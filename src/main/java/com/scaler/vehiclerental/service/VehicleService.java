package com.scaler.vehiclerental.service;

import com.scaler.vehiclerental.dto.VehicleRequestDTO;
import com.scaler.vehiclerental.dto.VehicleResponseDTO;
import com.scaler.vehiclerental.entity.Vehicle;
import com.scaler.vehiclerental.enums.VehicleStatus;
import com.scaler.vehiclerental.exception.ResourceNotFoundException;
import com.scaler.vehiclerental.mapper.VehicleMapper;
import com.scaler.vehiclerental.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleService(VehicleRepository vehicleRepository, VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional
    @CacheEvict(value = "vehicles", allEntries = true)
    public VehicleResponseDTO addVehicle(VehicleRequestDTO vehicleRequestDTO) {
        Assert.notNull(vehicleRequestDTO, "Vehicle request cannot be null");
        log.debug("Mapping VehicleRequestDTO to Vehicle entity");
        Vehicle vehicle = vehicleMapper.toEntity(vehicleRequestDTO);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        log.debug("Saving new vehicle to the database");
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.debug("Mapping saved Vehicle entity to VehicleResponseDTO");
        return vehicleMapper.toResponseDTO(savedVehicle);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "vehicles", key = "'all'")
    public List<VehicleResponseDTO> getAllVehicles() {
        log.debug("Fetching all vehicles from the database");
        return vehicleRepository.findAll().stream()
                .map(vehicleMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "vehicles", key = "#id")
    public VehicleResponseDTO getVehicleById(Long id) {
        log.debug("Fetching vehicle with id: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        log.debug("Found vehicle with id: {}. Mapping to DTO.", id);
        return vehicleMapper.toResponseDTO(vehicle);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "vehicles", key = "'available'")
    public List<VehicleResponseDTO> getAvailableVehicles() {
        log.debug("Fetching all available vehicles from the database");
        return vehicleRepository.findByStatus(VehicleStatus.AVAILABLE).stream()
                .map(vehicleMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @CachePut(value = "vehicles", key = "#id")
    @CacheEvict(value = "vehicles", allEntries = true)
    public VehicleResponseDTO updateVehicle(Long id, VehicleRequestDTO updatedVehicleDTO) {
        Assert.notNull(updatedVehicleDTO, "Vehicle request cannot be null");
        log.debug("Fetching vehicle with id: {} for update", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        log.debug("Updating entity with data from DTO");
        vehicleMapper.updateEntityFromDTO(updatedVehicleDTO, vehicle);

        log.debug("Saving updated vehicle to the database");
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponseDTO(updatedVehicle);
    }

    @Transactional
    @CacheEvict(value = "vehicles", allEntries = true)
    public void deleteVehicle(Long id) {
        log.debug("Checking for existence of vehicle with id: {}", id);
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }
        log.debug("Deleting vehicle with id: {}", id);
        vehicleRepository.deleteById(id);
    }
}

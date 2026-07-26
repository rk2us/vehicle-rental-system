package com.scaler.vehiclerental.service;

import com.scaler.vehiclerental.dto.VehicleRequestDTO;
import com.scaler.vehiclerental.dto.VehicleResponseDTO;
import com.scaler.vehiclerental.entity.Vehicle;
import com.scaler.vehiclerental.enums.VehicleStatus;
import com.scaler.vehiclerental.enums.VehicleType;
import com.scaler.vehiclerental.exception.ResourceNotFoundException;
import com.scaler.vehiclerental.mapper.VehicleMapper;
import com.scaler.vehiclerental.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleService vehicleService;

    private Vehicle vehicle;
    private VehicleRequestDTO vehicleRequestDTO;
    private VehicleResponseDTO vehicleResponseDTO;

    @BeforeEach
    void setUp() {
        vehicle = new Vehicle(1L, "ABC-123", "Toyota", "Camry", VehicleType.CAR, 50.0, VehicleStatus.AVAILABLE);
        vehicleRequestDTO = new VehicleRequestDTO();
        vehicleRequestDTO.setBrand("Toyota");
        vehicleRequestDTO.setModel("Camry");
        vehicleRequestDTO.setVehicleNumber("ABC-123");
        vehicleRequestDTO.setVehicleType(VehicleType.CAR);
        vehicleRequestDTO.setRentPerDay(50.0);

        vehicleResponseDTO = new VehicleResponseDTO();
        vehicleResponseDTO.setId(1L);
        vehicleResponseDTO.setBrand("Toyota");
        vehicleResponseDTO.setModel("Camry");
        vehicleResponseDTO.setVehicleNumber("ABC-123");
        vehicleResponseDTO.setVehicleType(VehicleType.CAR);
        vehicleResponseDTO.setRentPerDay(50.0);
        vehicleResponseDTO.setStatus(VehicleStatus.AVAILABLE);
    }

    @Test
    @DisplayName("should add a new vehicle successfully")
    void shouldAddVehicleSuccessfully() {
        // Arrange
        Vehicle newVehicle = new Vehicle(null, "ABC-123", "Toyota", "Camry", VehicleType.CAR, 50.0, VehicleStatus.AVAILABLE);
        when(vehicleMapper.toEntity(vehicleRequestDTO)).thenReturn(newVehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle); // Simulate saving and getting ID
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(vehicleResponseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.addVehicle(vehicleRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(vehicleResponseDTO.getId(), result.getId());
        assertEquals(VehicleStatus.AVAILABLE, newVehicle.getStatus()); // Verify status set
        verify(vehicleMapper, times(1)).toEntity(vehicleRequestDTO);
        verify(vehicleRepository, times(1)).save(newVehicle);
        verify(vehicleMapper, times(1)).toResponseDTO(vehicle);
    }

    @Test
    @DisplayName("should throw IllegalArgumentException when adding a null vehicle request")
    void shouldThrowIllegalArgumentExceptionWhenAddingNullVehicleRequest() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> vehicleService.addVehicle(null));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw DataIntegrityViolationException when vehicle number already exists")
    void shouldThrowDataIntegrityViolationExceptionWhenVehicleNumberExists() {
        // Arrange
        when(vehicleMapper.toEntity(any(VehicleRequestDTO.class))).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenThrow(DataIntegrityViolationException.class);

        // Act & Assert
        assertThrows(DataIntegrityViolationException.class, () -> vehicleService.addVehicle(vehicleRequestDTO));
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("should return all vehicles successfully")
    void shouldReturnAllVehiclesSuccessfully() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(vehicle);
        List<VehicleResponseDTO> expectedResponse = Arrays.asList(vehicleResponseDTO);
        when(vehicleRepository.findAll()).thenReturn(vehicles);
        when(vehicleMapper.toResponseDTO(any(Vehicle.class))).thenReturn(vehicleResponseDTO);

        // Act
        List<VehicleResponseDTO> result = vehicleService.getAllVehicles();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(expectedResponse.get(0).getId(), result.get(0).getId());
        verify(vehicleRepository, times(1)).findAll();
        verify(vehicleMapper, times(1)).toResponseDTO(any(Vehicle.class));
    }

    @Test
    @DisplayName("should return an empty list when no vehicles are found")
    void shouldReturnEmptyListWhenNoVehiclesFound() {
        // Arrange
        when(vehicleRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<VehicleResponseDTO> result = vehicleService.getAllVehicles();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(vehicleRepository, times(1)).findAll();
        verify(vehicleMapper, never()).toResponseDTO(any(Vehicle.class)); // Mapper should not be called
    }

    @Test
    @DisplayName("should return vehicle by ID successfully")
    void shouldReturnVehicleByIdSuccessfully() {
        // Arrange
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(vehicleResponseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.getVehicleById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(vehicleResponseDTO.getId(), result.getId());
        verify(vehicleRepository, times(1)).findById(1L);
        verify(vehicleMapper, times(1)).toResponseDTO(vehicle);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when vehicle by ID does not exist")
    void shouldThrowResourceNotFoundExceptionWhenVehicleByIdDoesNotExist() {
        // Arrange
        when(vehicleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getVehicleById(99L));
        verify(vehicleRepository, times(1)).findById(99L);
        verify(vehicleMapper, never()).toResponseDTO(any(Vehicle.class)); // Mapper should not be called
    }

    @Test
    @DisplayName("should return all available vehicles successfully")
    void shouldReturnAllAvailableVehiclesSuccessfully() {
        // Arrange
        List<Vehicle> availableVehicles = Arrays.asList(vehicle);
        List<VehicleResponseDTO> expectedResponse = Arrays.asList(vehicleResponseDTO);
        when(vehicleRepository.findByStatus(VehicleStatus.AVAILABLE)).thenReturn(availableVehicles);
        when(vehicleMapper.toResponseDTO(any(Vehicle.class))).thenReturn(vehicleResponseDTO);

        // Act
        List<VehicleResponseDTO> result = vehicleService.getAvailableVehicles();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(expectedResponse.get(0).getId(), result.get(0).getId());
        verify(vehicleRepository, times(1)).findByStatus(VehicleStatus.AVAILABLE);
        verify(vehicleMapper, times(1)).toResponseDTO(any(Vehicle.class));
    }

    @Test
    @DisplayName("should return empty list when no available vehicles are found")
    void shouldReturnEmptyListWhenNoAvailableVehiclesFound() {
        // Arrange
        when(vehicleRepository.findByStatus(VehicleStatus.AVAILABLE)).thenReturn(Arrays.asList());

        // Act
        List<VehicleResponseDTO> result = vehicleService.getAvailableVehicles();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(vehicleRepository, times(1)).findByStatus(VehicleStatus.AVAILABLE);
        verify(vehicleMapper, never()).toResponseDTO(any(Vehicle.class)); // Mapper should not be called
    }

    @Test
    @DisplayName("should update an existing vehicle successfully")
    void shouldUpdateExistingVehicleSuccessfully() {
        // Arrange
        Vehicle updatedVehicleEntity = new Vehicle(1L, "ABC-123", "Honda", "Civic", VehicleType.CAR, 60.0, VehicleStatus.AVAILABLE);
        VehicleRequestDTO updateRequestDTO = new VehicleRequestDTO();
        updateRequestDTO.setBrand("Honda");
        updateRequestDTO.setModel("Civic");
        updateRequestDTO.setVehicleNumber("ABC-123");
        updateRequestDTO.setVehicleType(VehicleType.CAR);
        updateRequestDTO.setRentPerDay(60.0);

        VehicleResponseDTO updatedResponseDTO = new VehicleResponseDTO();
        updatedResponseDTO.setId(1L);
        updatedResponseDTO.setBrand("Honda");
        updatedResponseDTO.setModel("Civic");
        updatedResponseDTO.setVehicleNumber("ABC-123");
        updatedResponseDTO.setVehicleType(VehicleType.CAR);
        updatedResponseDTO.setRentPerDay(60.0);
        updatedResponseDTO.setStatus(VehicleStatus.AVAILABLE);

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle)); // Original vehicle
        doNothing().when(vehicleMapper).updateEntityFromDTO(updateRequestDTO, vehicle); // Mapper updates original
        when(vehicleRepository.save(vehicle)).thenReturn(updatedVehicleEntity); // Save returns updated entity
        when(vehicleMapper.toResponseDTO(updatedVehicleEntity)).thenReturn(updatedResponseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.updateVehicle(1L, updateRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updatedResponseDTO.getBrand(), result.getBrand());
        assertEquals(updatedResponseDTO.getRentPerDay(), result.getRentPerDay());
        verify(vehicleRepository, times(1)).findById(1L);
        verify(vehicleMapper, times(1)).updateEntityFromDTO(updateRequestDTO, vehicle);
        verify(vehicleRepository, times(1)).save(vehicle);
        verify(vehicleMapper, times(1)).toResponseDTO(updatedVehicleEntity);
    }

    @Test
    @DisplayName("should throw IllegalArgumentException when updating with a null vehicle request")
    void shouldThrowIllegalArgumentExceptionWhenUpdatingWithNullVehicleRequest() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> vehicleService.updateVehicle(1L, null));
        verify(vehicleRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when updating a non-existent vehicle")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingNonExistentVehicle() {
        // Arrange
        when(vehicleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.updateVehicle(99L, vehicleRequestDTO));
        verify(vehicleRepository, times(1)).findById(99L);
        verify(vehicleMapper, never()).updateEntityFromDTO(any(VehicleRequestDTO.class), any(Vehicle.class));
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("should delete an existing vehicle successfully")
    void shouldDeleteExistingVehicleSuccessfully() {
        // Arrange
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(1L);

        // Act
        vehicleService.deleteVehicle(1L);

        // Assert
        verify(vehicleRepository, times(1)).existsById(1L);
        verify(vehicleRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when deleting a non-existent vehicle")
    void shouldThrowResourceNotFoundExceptionWhenDeletingNonExistentVehicle() {
        // Arrange
        when(vehicleRepository.existsById(anyLong())).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.deleteVehicle(99L));
        verify(vehicleRepository, times(1)).existsById(99L);
        verify(vehicleRepository, never()).deleteById(anyLong());
    }
}

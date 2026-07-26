package com.scaler.vehiclerental.service;

import com.scaler.vehiclerental.dto.BookingRequestDTO;
import com.scaler.vehiclerental.dto.BookingResponseDTO;
import com.scaler.vehiclerental.entity.Booking;
import com.scaler.vehiclerental.entity.Customer;
import com.scaler.vehiclerental.entity.Vehicle;
import com.scaler.vehiclerental.enums.VehicleStatus;
import com.scaler.vehiclerental.exception.ResourceNotFoundException;
import com.scaler.vehiclerental.exception.VehicleNotAvailableException;
import com.scaler.vehiclerental.mapper.BookingMapper;
import com.scaler.vehiclerental.repository.BookingRepository;
import com.scaler.vehiclerental.repository.CustomerRepository;
import com.scaler.vehiclerental.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private BookingMapper bookingMapper;

    @InjectMocks
    private BookingService bookingService;

    private Customer customer;
    private Vehicle availableVehicle;
    private Vehicle rentedVehicle;
    private BookingRequestDTO bookingRequestDTO;
    private Booking newBooking;
    private Booking existingBooking;
    private BookingResponseDTO bookingResponseDTO;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);

        availableVehicle = new Vehicle();
        availableVehicle.setId(1L);
        availableVehicle.setStatus(VehicleStatus.AVAILABLE);
        availableVehicle.setRentPerDay(50.0);

        rentedVehicle = new Vehicle();
        rentedVehicle.setId(2L);
        rentedVehicle.setStatus(VehicleStatus.RENTED);
        rentedVehicle.setRentPerDay(100.0);

        bookingRequestDTO = new BookingRequestDTO();
        bookingRequestDTO.setCustomerId(1L);
        bookingRequestDTO.setVehicleId(1L);
        bookingRequestDTO.setStartDate(LocalDate.now().plusDays(1));
        bookingRequestDTO.setEndDate(LocalDate.now().plusDays(3));

        newBooking = new Booking();
        newBooking.setCustomer(customer);
        newBooking.setVehicle(availableVehicle);
        newBooking.setStartDate(bookingRequestDTO.getStartDate());
        newBooking.setEndDate(bookingRequestDTO.getEndDate());
        newBooking.setTotalAmount(100.0); // 2 days * 50.0
        newBooking.setReturned(false);

        existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setVehicle(rentedVehicle); // A booking for a rented vehicle
        existingBooking.setReturned(false);

        bookingResponseDTO = new BookingResponseDTO();
        bookingResponseDTO.setId(1L);
        bookingResponseDTO.setCustomerId(1L);
        bookingResponseDTO.setVehicleId(1L);
        bookingResponseDTO.setStartDate(LocalDate.now().plusDays(1));
        bookingResponseDTO.setEndDate(LocalDate.now().plusDays(3));
        bookingResponseDTO.setTotalAmount(100.0);
        bookingResponseDTO.setReturned(false);
    }

    @Test
    @DisplayName("should rent a vehicle successfully")
    void shouldRentVehicleSuccessfully() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));
        when(bookingRepository.save(any(Booking.class))).thenReturn(newBooking);
        when(bookingMapper.toResponseDTO(any(Booking.class))).thenReturn(bookingResponseDTO);

        // Act
        BookingResponseDTO result = bookingService.rentVehicle(bookingRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(VehicleStatus.RENTED, availableVehicle.getStatus());
        verify(vehicleRepository, times(1)).save(availableVehicle);
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(bookingMapper, times(1)).toResponseDTO(any(Booking.class));
    }

    @Test
    @DisplayName("should throw IllegalArgumentException when renting with a null booking request")
    void shouldThrowIllegalArgumentExceptionWhenRentingWithNullBookingRequest() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> bookingService.rentVehicle(null));
        verify(customerRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when customer does not exist during rent")
    void shouldThrowResourceNotFoundExceptionWhenCustomerDoesNotExistDuringRent() {
        // Arrange
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> bookingService.rentVehicle(bookingRequestDTO));
        verify(vehicleRepository, never()).findById(anyLong());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when vehicle does not exist during rent")
    void shouldThrowResourceNotFoundExceptionWhenVehicleDoesNotExistDuringRent() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> bookingService.rentVehicle(bookingRequestDTO));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("should throw VehicleNotAvailableException when vehicle is not available for rent")
    void shouldThrowVehicleNotAvailableExceptionWhenVehicleIsNotAvailable() {
        // Arrange
        bookingRequestDTO.setVehicleId(2L); // Use the rented vehicle ID
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(rentedVehicle));

        // Act & Assert
        assertThrows(VehicleNotAvailableException.class, () -> bookingService.rentVehicle(bookingRequestDTO));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("should throw IllegalArgumentException when end date is not after start date")
    void shouldThrowIllegalArgumentExceptionWhenEndDateIsNotAfterStartDate() {
        // Arrange
        bookingRequestDTO.setEndDate(bookingRequestDTO.getStartDate().minusDays(1)); // Invalid date range
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> bookingService.rentVehicle(bookingRequestDTO));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("should return a vehicle successfully")
    void shouldReturnVehicleSuccessfully() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(existingBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(existingBooking);
        when(bookingMapper.toResponseDTO(any(Booking.class))).thenReturn(bookingResponseDTO);

        // Act
        BookingResponseDTO result = bookingService.returnVehicle(1L);

        // Assert
        assertNotNull(result);
        assertTrue(existingBooking.getReturned());
        assertEquals(VehicleStatus.AVAILABLE, rentedVehicle.getStatus()); // Verify vehicle status changed
        verify(vehicleRepository, times(1)).save(rentedVehicle);
        verify(bookingRepository, times(1)).save(existingBooking);
        verify(bookingMapper, times(1)).toResponseDTO(any(Booking.class));
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when returning a non-existent booking")
    void shouldThrowResourceNotFoundExceptionWhenReturningNonExistentBooking() {
        // Arrange
        when(bookingRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> bookingService.returnVehicle(99L));
        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("should return all bookings successfully")
    void shouldReturnAllBookingsSuccessfully() {
        // Arrange
        List<Booking> bookings = Arrays.asList(newBooking);
        when(bookingRepository.findAll()).thenReturn(bookings);
        when(bookingMapper.toResponseDTO(any(Booking.class))).thenReturn(bookingResponseDTO);

        // Act
        List<BookingResponseDTO> result = bookingService.getAllBookings();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(bookingRepository, times(1)).findAll();
        verify(bookingMapper, times(1)).toResponseDTO(any(Booking.class));
    }

    @Test
    @DisplayName("should return an empty list when no bookings are found")
    void shouldReturnEmptyListWhenNoBookingsFound() {
        // Arrange
        when(bookingRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<BookingResponseDTO> result = bookingService.getAllBookings();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookingRepository, times(1)).findAll();
        verify(bookingMapper, never()).toResponseDTO(any(Booking.class));
    }

    @Test
    @DisplayName("should return booking by ID successfully")
    void shouldReturnBookingByIdSuccessfully() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(newBooking));
        when(bookingMapper.toResponseDTO(any(Booking.class))).thenReturn(bookingResponseDTO);

        // Act
        BookingResponseDTO result = bookingService.getBookingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(bookingResponseDTO.getId(), result.getId());
        verify(bookingRepository, times(1)).findById(1L);
        verify(bookingMapper, times(1)).toResponseDTO(any(Booking.class));
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when booking by ID does not exist")
    void shouldThrowResourceNotFoundExceptionWhenBookingByIdDoesNotExist() {
        // Arrange
        when(bookingRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getBookingById(99L));
        verify(bookingRepository, times(1)).findById(99L);
        verify(bookingMapper, never()).toResponseDTO(any(Booking.class));
    }
}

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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final BookingMapper bookingMapper;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleRepository vehicleRepository,
            CustomerRepository customerRepository,
            BookingMapper bookingMapper
    ) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.bookingMapper = bookingMapper;
    }

    @Transactional
    public BookingResponseDTO rentVehicle(BookingRequestDTO bookingRequest) {
        Assert.notNull(bookingRequest, "Booking request cannot be null");
        log.debug("Attempting to rent vehicle with request: {}", bookingRequest);

        Customer customer = customerRepository.findById(bookingRequest.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + bookingRequest.getCustomerId()));

        Vehicle vehicle = vehicleRepository.findById(bookingRequest.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + bookingRequest.getVehicleId()));

        log.debug("Found customer {} and vehicle {}", customer.getId(), vehicle.getId());

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new VehicleNotAvailableException("Vehicle with id " + vehicle.getId() + " is not available for rent.");
        }

        long days = ChronoUnit.DAYS.between(
                bookingRequest.getStartDate(),
                bookingRequest.getEndDate()
        );
        if (days <= 0) {
            throw new IllegalArgumentException("End date must be after start date.");
        }

        double totalAmount = days * vehicle.getRentPerDay();

        Booking newBooking = new Booking();
        newBooking.setCustomer(customer);
        newBooking.setVehicle(vehicle);
        newBooking.setStartDate(bookingRequest.getStartDate());
        newBooking.setEndDate(bookingRequest.getEndDate());
        newBooking.setTotalAmount(totalAmount);
        newBooking.setReturned(false);

        vehicle.setStatus(VehicleStatus.RENTED);
        log.debug("Updating vehicle {} status to RENTED", vehicle.getId());
        vehicleRepository.save(vehicle);

        log.debug("Saving new booking to the database");
        Booking savedBooking = bookingRepository.save(newBooking);

        return bookingMapper.toResponseDTO(savedBooking);
    }

    @Transactional
    public BookingResponseDTO returnVehicle(Long bookingId) {
        log.debug("Attempting to return vehicle for booking id: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        Vehicle vehicle = booking.getVehicle();
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        booking.setReturned(true);

        log.debug("Updating vehicle {} status to AVAILABLE", vehicle.getId());
        vehicleRepository.save(vehicle);

        log.debug("Updating booking {} as returned", booking.getId());
        Booking updatedBooking = bookingRepository.save(booking);

        return bookingMapper.toResponseDTO(updatedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getAllBookings() {
        log.debug("Fetching all bookings from the database");
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingById(Long id) {
        log.debug("Fetching booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return bookingMapper.toResponseDTO(booking);
    }
}

package com.scaler.vehiclerental.controller;

import com.scaler.vehiclerental.dto.BookingRequestDTO;
import com.scaler.vehiclerental.dto.BookingResponseDTO;
import com.scaler.vehiclerental.service.BookingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponseDTO rentVehicle(@Valid @RequestBody BookingRequestDTO bookingRequestDTO) {
        log.info("Received request to rent a vehicle");
        BookingResponseDTO bookingResponse = bookingService.rentVehicle(bookingRequestDTO);
        log.info("Successfully created new booking with id: {}", bookingResponse.getId());
        return bookingResponse;
    }

    @PutMapping("/{bookingId}/return")
    public BookingResponseDTO returnVehicle(@PathVariable Long bookingId) {
        log.info("Received request to return vehicle for booking id: {}", bookingId);
        BookingResponseDTO bookingResponse = bookingService.returnVehicle(bookingId);
        log.info("Successfully processed return for booking id: {}", bookingId);
        return bookingResponse;
    }

    @GetMapping
    public List<BookingResponseDTO> getAllBookings() {
        log.info("Received request to get all bookings");
        List<BookingResponseDTO> bookings = bookingService.getAllBookings();
        log.info("Found {} bookings", bookings.size());
        return bookings;
    }

    @GetMapping("/{id}")
    public BookingResponseDTO getBookingById(@PathVariable Long id) {
        log.info("Received request to get booking by id: {}", id);
        BookingResponseDTO booking = bookingService.getBookingById(id);
        log.info("Found booking with id: {}", id);
        return booking;
    }
}

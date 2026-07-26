package com.scaler.vehiclerental.repository;

import com.scaler.vehiclerental.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
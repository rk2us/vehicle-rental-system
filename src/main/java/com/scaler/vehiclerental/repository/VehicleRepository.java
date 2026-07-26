package com.scaler.vehiclerental.repository;

import com.scaler.vehiclerental.entity.Vehicle;
import com.scaler.vehiclerental.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByStatus(VehicleStatus status);
}
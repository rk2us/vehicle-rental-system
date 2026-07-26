package com.scaler.vehiclerental.dto;

import com.scaler.vehiclerental.enums.VehicleStatus;
import com.scaler.vehiclerental.enums.VehicleType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleResponseDTO {
    private Long id;
    private String brand;
    private String model;
    private String vehicleNumber;
    private VehicleType vehicleType;
    private double rentPerDay;
    private VehicleStatus status;
}

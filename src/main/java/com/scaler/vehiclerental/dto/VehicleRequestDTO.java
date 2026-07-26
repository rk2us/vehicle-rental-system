package com.scaler.vehiclerental.dto;

import com.scaler.vehiclerental.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleRequestDTO {

    @NotBlank(message = "Brand cannot be blank")
    private String brand;

    @NotBlank(message = "Model cannot be blank")
    private String model;

    @NotBlank(message = "Vehicle number cannot be blank")
    private String vehicleNumber;

    @NotNull(message = "Vehicle type cannot be null")
    private VehicleType vehicleType;

    @Positive(message = "Rent per day must be positive")
    private double rentPerDay;
}

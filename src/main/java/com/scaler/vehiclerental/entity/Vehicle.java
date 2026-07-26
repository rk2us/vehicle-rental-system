package com.scaler.vehiclerental.entity;

import com.scaler.vehiclerental.enums.VehicleStatus;
import com.scaler.vehiclerental.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String vehicleNumber;

    private String brand;

    private String model;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    private Double rentPerDay;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status;
}
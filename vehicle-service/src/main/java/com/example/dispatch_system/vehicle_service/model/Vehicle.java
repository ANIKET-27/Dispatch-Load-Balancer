package com.example.dispatch_system.vehicle_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehicles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    @Id
    private String vehicleId;
    private double capacity;
    private double currentLoad;
    private double currentLatitude;
    private double currentLongitude;
    private String currentAddress;

    private double totalDistance;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status;

    @Version // For optimistic locking
    private Long version;
}


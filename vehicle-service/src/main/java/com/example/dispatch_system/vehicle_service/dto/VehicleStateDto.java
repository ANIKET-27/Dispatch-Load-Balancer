package com.example.dispatch_system.vehicle_service.dto;

public record VehicleStateDto(
        String vehicleId,
        double capacity,
        double currentLoad,
        double latitude,
        double longitude,
        Long version
) {}

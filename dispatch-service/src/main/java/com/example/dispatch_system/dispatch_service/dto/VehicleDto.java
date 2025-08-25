package com.example.dispatch_system.dispatch_service.dto;

public record VehicleDto(
        String vehicleId,
        double capacity,
        double currentLoad,
        double latitude,
        double longitude,
        Long version
) {}

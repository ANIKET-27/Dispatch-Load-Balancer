package com.example.dispatch_system.vehicle_service.dto;

public record VehicleInfoDto(
        String vehicleId,
        double totalLoad,
        double totalDistance
) {}

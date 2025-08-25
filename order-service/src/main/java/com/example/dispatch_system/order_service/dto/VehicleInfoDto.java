package com.example.dispatch_system.order_service.dto;

public record VehicleInfoDto(
        String vehicleId,
        double totalLoad,
        double totalDistance
) {}

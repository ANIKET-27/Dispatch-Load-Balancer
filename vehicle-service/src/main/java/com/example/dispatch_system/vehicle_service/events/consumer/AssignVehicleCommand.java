package com.example.dispatch_system.vehicle_service.events.consumer;

public record AssignVehicleCommand(
        String orderId,
        String vehicleId,
        Long version,
        double packageWeight,
        double orderLatitude,
        double orderLongitude
) {}

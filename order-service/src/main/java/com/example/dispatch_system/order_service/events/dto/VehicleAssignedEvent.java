package com.example.dispatch_system.order_service.events.dto;

public record VehicleAssignedEvent(
        String orderId,
        String vehicleId
) {}

package com.example.dispatch_system.vehicle_service.events.dto;

public record VehicleAssignmentFailedEvent(String orderId, String vehicleId, String reason) {}


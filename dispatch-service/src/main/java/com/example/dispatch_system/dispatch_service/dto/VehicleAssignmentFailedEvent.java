package com.example.dispatch_system.dispatch_service.dto;

public record VehicleAssignmentFailedEvent(String orderId, String vehicleId, String reason) {}


package com.example.dispatch_system.dispatch_service.dto;

public record AssignVehicleCommand(String orderId, String vehicleId, Long version, double packageWeight, double orderLatitude, double orderLongitude) {}


package com.example.dispatch_system.order_service.dto;

import com.example.dispatch_system.order_service.model.Order;

import java.util.List;

public record VehiclePlanDto(
        String vehicleId,
        double totalLoad,
        String totalDistance,
        List<Order> assignedOrders
) {}


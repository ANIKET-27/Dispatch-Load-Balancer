package com.example.dispatch_system.order_service.events.dto;

import com.example.dispatch_system.order_service.model.Priority;

public record OrderCreatedEvent(
        String orderId,
        double latitude,
        double longitude,
        double packageWeight,
        Priority priority
) {}

package com.example.dispatch_system.dispatch_service.dto;

public record OrderCreatedEvent(String orderId, double latitude, double longitude, double packageWeight, Priority priority) {}


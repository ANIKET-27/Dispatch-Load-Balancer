package com.example.dispatch_system.order_service.dto;


import com.example.dispatch_system.order_service.model.Priority;
import jakarta.validation.constraints.*;

public record OrderDto(
        @NotBlank String orderId,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotBlank String address,
        @NotNull @Positive Double packageWeight,
        @NotNull Priority priority
) {}

package com.example.dispatch_system.vehicle_service.dto;

import jakarta.validation.constraints.*;

public record VehicleDto(
        @NotBlank String vehicleId,
        @NotNull @Positive double capacity,
        @NotNull double currentLatitude,
        @NotNull double currentLongitude,
        @NotBlank String currentAddress
) {}

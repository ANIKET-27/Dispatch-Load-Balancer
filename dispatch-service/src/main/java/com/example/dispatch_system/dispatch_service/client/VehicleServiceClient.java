package com.example.dispatch_system.dispatch_service.client;

import com.example.dispatch_system.dispatch_service.dto.VehicleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "VEHICLE-SERVICE")
public interface VehicleServiceClient {
    @GetMapping("/api/vehicles/search")
    List<VehicleDto> findNearbyAvailableVehicles(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam("radius") double radius,
            @RequestParam("packageWeight") double packageWeight);
}


package com.example.dispatch_system.vehicle_service.controller;

import com.example.dispatch_system.vehicle_service.dto.VehicleDto;
import com.example.dispatch_system.vehicle_service.dto.VehicleInfoDto;
import com.example.dispatch_system.vehicle_service.dto.VehicleStateDto;
import com.example.dispatch_system.vehicle_service.model.Vehicle;
import com.example.dispatch_system.vehicle_service.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<Map<String, String>> createVehicles(@Valid @RequestBody Map<String, List<VehicleDto>> request) {
        vehicleService.createVehicles(request.get("vehicles"));
        Map<String, String> response = Collections.singletonMap("message", "Vehicle details accepted.");
        return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
    }

    @GetMapping("/search")
    public ResponseEntity<List<VehicleStateDto>> findNearbyAvailableVehicles(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam double radius,
            @RequestParam double packageWeight) {
        List<Vehicle> vehicles = vehicleService.findNearbyAvailableVehicles(lat, lon, radius, packageWeight);
        List<VehicleStateDto> dtos = vehicles.stream().map(this::mapToStateDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/info")
    public ResponseEntity<List<VehicleInfoDto>> getVehicleStates(@RequestParam("vehicleIds") Set<String> vehicleIds) {
        List<VehicleInfoDto> states = vehicleService.getVehicleStates(vehicleIds);
        return ResponseEntity.ok(states);
    }

    private VehicleStateDto mapToStateDto(Vehicle vehicle) {
        return new VehicleStateDto(
                vehicle.getVehicleId(),
                vehicle.getCapacity(),
                vehicle.getCurrentLoad(),
                vehicle.getCurrentLatitude(),
                vehicle.getCurrentLongitude(),
                vehicle.getVersion()
        );
    }
}


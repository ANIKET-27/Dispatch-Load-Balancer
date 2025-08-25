package com.example.dispatch_system.order_service.client;

import com.example.dispatch_system.order_service.dto.VehicleInfoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@FeignClient(name = "VEHICLE-SERVICE")
public interface VehicleServiceClient {
    @GetMapping("/api/vehicles/info")
    List<VehicleInfoDto> getVehicleStates(@RequestParam("vehicleIds") Set<String> vehicleIds);
}

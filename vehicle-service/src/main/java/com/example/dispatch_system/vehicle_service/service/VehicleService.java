package com.example.dispatch_system.vehicle_service.service;

import com.example.dispatch_system.vehicle_service.dto.VehicleDto;
import com.example.dispatch_system.vehicle_service.dto.VehicleInfoDto;
import com.example.dispatch_system.vehicle_service.events.consumer.AssignVehicleCommand;
import com.example.dispatch_system.vehicle_service.events.publisher.VehicleEventPublisher;
import com.example.dispatch_system.vehicle_service.model.Vehicle;
import com.example.dispatch_system.vehicle_service.model.VehicleStatus;
import com.example.dispatch_system.vehicle_service.repository.VehicleLocationRepository;
import com.example.dispatch_system.vehicle_service.repository.VehicleRepository;
import com.example.dispatch_system.vehicle_service.util.HaversineUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleLocationRepository vehicleLocationRepository;
    private final VehicleEventPublisher eventPublisher;

    @Transactional
    public void createVehicles(List<VehicleDto> vehicleDtos) {
        List<Vehicle> vehicles = vehicleDtos.stream().map(this::mapToEntity).collect(Collectors.toList());
        vehicleRepository.saveAll(vehicles);
        log.info("Saved {} vehicles to PostgreSQL.", vehicles.size());

        vehicles.forEach(vehicle -> vehicleLocationRepository.updateVehicleLocation(
                vehicle.getVehicleId(),
                vehicle.getCurrentLongitude(),
                vehicle.getCurrentLatitude()
        ));
        log.info("Updated locations for {} vehicles in Redis.", vehicles.size());
    }

    public List<Vehicle> findNearbyAvailableVehicles(double lat, double lon, double radius, double packageWeight) {
        List<String> vehicleIds = vehicleLocationRepository.findVehiclesWithinRadius(lon, lat, radius);
        if (vehicleIds.isEmpty()) {
            return List.of();
        }
        return vehicleRepository.findAllById(vehicleIds).stream()
                .filter(v -> v.getStatus() == VehicleStatus.AVAILABLE
                        || (( v.getStatus() == VehicleStatus.ON_TRIP) && ((v.getCapacity() - v.getCurrentLoad()) >= packageWeight)))
                .toList();
    }

    @Transactional
    public void attemptAssignment(AssignVehicleCommand command) {
        String vehicleId = command.vehicleId();
        String orderId = command.orderId();

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found: " + vehicleId));

        if (!vehicle.getVersion().equals(command.version())) {
            log.warn("Race condition detected for vehicleId: {}. Expected version: {}, found: {}. Assignment for orderId: {} failed.",
                    vehicleId, command.version(), vehicle.getVersion(), orderId);
            eventPublisher.publishVehicleAssignmentFailed(orderId, vehicleId, "Race condition: Vehicle state changed.");
            return;
        }

        if (vehicle.getStatus() == VehicleStatus.OFFLINE) {
            log.warn("Vehicle {} is not available. Status: {}. Assignment for orderId: {} failed.", vehicleId, vehicle.getStatus(), orderId);
            eventPublisher.publishVehicleAssignmentFailed(orderId, vehicleId, "Vehicle not available.");
            return;
        }

        if ((vehicle.getCurrentLoad() + command.packageWeight()) > vehicle.getCapacity()) {
            log.warn("Vehicle {} has insufficient capacity. Assignment for orderId: {} failed.", vehicleId, orderId);
            eventPublisher.publishVehicleAssignmentFailed(orderId, vehicleId, "Insufficient capacity.");
            return;
        }


        double distanceToOrder = HaversineUtil.distance(
                vehicle.getCurrentLatitude(), vehicle.getCurrentLongitude(),
                command.orderLatitude(), command.orderLongitude()
        );

        vehicle.setStatus(VehicleStatus.ON_TRIP);
        vehicle.setCurrentLoad(vehicle.getCurrentLoad() + command.packageWeight());
        vehicle.setTotalDistance(vehicle.getTotalDistance() + distanceToOrder);

        vehicle.setCurrentLatitude(command.orderLatitude());
        vehicle.setCurrentLongitude(command.orderLongitude());

        vehicleRepository.save(vehicle);

        vehicleLocationRepository.updateVehicleLocation(vehicleId, vehicle.getCurrentLongitude(), vehicle.getCurrentLatitude());

        log.info("Successfully assigned order {} to vehicle {}. Distance added: {} km.", orderId, vehicleId, distanceToOrder);

        eventPublisher.publishVehicleAssigned(orderId, vehicleId);
    }

    private Vehicle mapToEntity(VehicleDto dto) {
        return Vehicle.builder()
                .vehicleId(dto.vehicleId())
                .capacity(dto.capacity())
                .currentLoad(0.0)
                .totalDistance(0.0)
                .currentLatitude(dto.currentLatitude())
                .currentLongitude(dto.currentLongitude())
                .currentAddress(dto.currentAddress())
                .status(VehicleStatus.AVAILABLE)
                .build();
    }

    @Transactional(readOnly = true)
    public List<VehicleInfoDto> getVehicleStates(Set<String> vehicleIds) {
        return vehicleRepository.findAllById(vehicleIds).stream()
                .map(this::mapToStateDto)
                .collect(Collectors.toList());
    }

    private VehicleInfoDto mapToStateDto(Vehicle vehicle) {
        return new VehicleInfoDto(
                vehicle.getVehicleId(),
                vehicle.getCurrentLoad(),
                vehicle.getTotalDistance()
        );
    }
}

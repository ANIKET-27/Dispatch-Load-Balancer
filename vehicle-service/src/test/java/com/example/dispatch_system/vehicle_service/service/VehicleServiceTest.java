package com.example.dispatch_system.vehicle_service.service;

import com.example.dispatch_system.vehicle_service.events.consumer.AssignVehicleCommand;
import com.example.dispatch_system.vehicle_service.events.publisher.VehicleEventPublisher;
import com.example.dispatch_system.vehicle_service.model.Vehicle;
import com.example.dispatch_system.vehicle_service.model.VehicleStatus;
import com.example.dispatch_system.vehicle_service.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private VehicleEventPublisher eventPublisher;

    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void attemptAssignment_whenVersionMismatch_shouldPublishFailedEvent() {
        AssignVehicleCommand command = new AssignVehicleCommand("ORD001", "VEH001", 1L, 10.0, 12.0, 77.0);
        Vehicle vehicle = Vehicle.builder().vehicleId("VEH001").version(2L).build(); // Version mismatch
        when(vehicleRepository.findById("VEH001")).thenReturn(Optional.of(vehicle));

        vehicleService.attemptAssignment(command);

        verify(eventPublisher, times(1)).publishVehicleAssignmentFailed(
                eq("ORD001"), eq("VEH001"), contains("Race condition")
        );
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void attemptAssignment_whenSuccessful_shouldUpdateVehicleAndPublishSuccessEvent() {
        AssignVehicleCommand command = new AssignVehicleCommand("ORD001", "VEH001", 1L, 10.0, 12.0, 77.0);

        Vehicle vehicle = Vehicle.builder()
                .vehicleId("VEH001")
                .version(1L)
                .status(VehicleStatus.AVAILABLE)
                .capacity(100.0)
                .currentLoad(20.0)
                .totalDistance(5.0)
                .currentLatitude(12.05)
                .currentLongitude(77.05)
                .build();
        when(vehicleRepository.findById("VEH001")).thenReturn(Optional.of(vehicle));

        vehicleService.attemptAssignment(command);

        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        verify(eventPublisher, times(1)).publishVehicleAssigned(eq("ORD001"), eq("VEH001"));
    }
}


package com.example.dispatch_system.dispatch_service.strategy;

import com.example.dispatch_system.dispatch_service.client.VehicleServiceClient;
import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import com.example.dispatch_system.dispatch_service.dto.Priority;
import com.example.dispatch_system.dispatch_service.dto.VehicleDto;
import com.example.dispatch_system.dispatch_service.events.publisher.DispatchEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressiveRadiusStrategyTest {

    @Mock
    private VehicleServiceClient vehicleServiceClient;

    @Mock
    private DispatchEventPublisher eventPublisher;

    @InjectMocks
    private ProgressiveRadiusStrategy strategy;

    @Test
    void dispatch_whenVehicleFoundOnFirstTry_shouldPublishCommand() {
        OrderCreatedEvent order = new OrderCreatedEvent("ORD001", 12.0, 77.0, 10.0, Priority.HIGH);
        VehicleDto vehicle = new VehicleDto("VEH001", 100.0, 20.0, 12.01, 77.01, 1L);
        when(vehicleServiceClient.findNearbyAvailableVehicles(anyDouble(), anyDouble(), eq(2.0), anyDouble()))
                .thenReturn(List.of(vehicle));

        strategy.dispatch(order, Collections.emptySet());

        verify(eventPublisher, times(1)).publishAssignVehicleCommand(eq(order), eq(vehicle));
    }

    @Test
    void dispatch_whenVehicleFoundOnSecondTry_shouldPublishCommand() {
        OrderCreatedEvent order = new OrderCreatedEvent("ORD001", 12.0, 77.0, 10.0, Priority.HIGH);
        VehicleDto vehicle = new VehicleDto("VEH001", 100.0, 20.0, 12.03, 77.03, 1L);
        when(vehicleServiceClient.findNearbyAvailableVehicles(anyDouble(), anyDouble(), eq(2.0), anyDouble()))
                .thenReturn(Collections.emptyList());
        when(vehicleServiceClient.findNearbyAvailableVehicles(anyDouble(), anyDouble(), eq(4.0), anyDouble()))
                .thenReturn(List.of(vehicle));

        strategy.dispatch(order, Collections.emptySet());

        verify(vehicleServiceClient, times(1)).findNearbyAvailableVehicles(anyDouble(), anyDouble(), eq(2.0), anyDouble());
        verify(vehicleServiceClient, times(1)).findNearbyAvailableVehicles(anyDouble(), anyDouble(), eq(4.0), anyDouble());
        verify(eventPublisher, times(1)).publishAssignVehicleCommand(eq(order), eq(vehicle));
    }

    @Test
    void dispatch_whenExcludedVehicleIsFound_shouldNotAssign() {
        OrderCreatedEvent order = new OrderCreatedEvent("ORD001", 12.0, 77.0, 10.0, Priority.HIGH);
        VehicleDto excludedVehicle = new VehicleDto("VEH001", 100.0, 20.0, 12.01, 77.01, 1L);
        when(vehicleServiceClient.findNearbyAvailableVehicles(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(excludedVehicle));

        strategy.dispatch(order, Set.of("VEH001"));

        verify(eventPublisher, never()).publishAssignVehicleCommand(any(), any());
    }
}



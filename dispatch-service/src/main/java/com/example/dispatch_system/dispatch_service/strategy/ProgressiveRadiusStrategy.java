package com.example.dispatch_system.dispatch_service.strategy;

import com.example.dispatch_system.dispatch_service.client.VehicleServiceClient;
import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import com.example.dispatch_system.dispatch_service.dto.VehicleDto;
import com.example.dispatch_system.dispatch_service.events.publisher.DispatchEventPublisher;
import com.example.dispatch_system.dispatch_service.util.HaversineUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProgressiveRadiusStrategy implements DispatchStrategy {

    private final VehicleServiceClient vehicleServiceClient;
    private final DispatchEventPublisher eventPublisher;

    private static final double INITIAL_RADIUS_KM = 2.0;
    private static final double MAX_RADIUS_KM = 20.0;
    private static final double RADIUS_MULTIPLIER = 2.0;

    @Override
    public void dispatch(OrderCreatedEvent order, Set<String> excludedVehicleIds) {
        double currentRadius = INITIAL_RADIUS_KM;

        log.info("Dispatching order {} with excluded vehicles: {}", order.orderId(), excludedVehicleIds);

        while (currentRadius <= MAX_RADIUS_KM) {
            log.debug("Searching for vehicles for order {} within {} km radius.", order.orderId(), currentRadius);
            List<VehicleDto> candidates = vehicleServiceClient.findNearbyAvailableVehicles(order.latitude(), order.longitude(), currentRadius, order.packageWeight());

            List<VehicleDto> eligible = candidates.stream()
                    .filter(v -> !excludedVehicleIds.contains(v.vehicleId()))
                    .filter(v -> (v.currentLoad() + order.packageWeight()) <= v.capacity())
                    .toList();

            if (!eligible.isEmpty()) {
                Optional<VehicleDto> bestVehicle = eligible.stream()
                        .min(Comparator.comparing(v -> HaversineUtil.distance(order.latitude(), order.longitude(), v.latitude(), v.longitude())));

                if (bestVehicle.isPresent()) {
                    VehicleDto chosenVehicle = bestVehicle.get();
                    log.info("Best vehicle found for order {}: {}. Attempting assignment.", order.orderId(), chosenVehicle.vehicleId());
                    eventPublisher.publishAssignVehicleCommand(order, chosenVehicle);
                    return; // Success, assignment command sent
                }
            }
            log.debug("No eligible vehicles found for order {} at {} km. Expanding radius.", order.orderId(), currentRadius);
            currentRadius *= RADIUS_MULTIPLIER;
        }

        log.warn("No vehicle found for order {} within the maximum radius of {} km.", order.orderId(), MAX_RADIUS_KM);
    }
}


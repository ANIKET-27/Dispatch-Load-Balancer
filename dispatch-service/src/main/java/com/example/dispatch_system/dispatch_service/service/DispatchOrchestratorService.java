package com.example.dispatch_system.dispatch_service.service;

import com.example.dispatch_system.dispatch_service.client.OrderServiceClient;
import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import com.example.dispatch_system.dispatch_service.dto.VehicleAssignmentFailedEvent;
import com.example.dispatch_system.dispatch_service.strategy.DispatchStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispatchOrchestratorService {

    private final DispatchStrategy dispatchStrategy;
    private final OrderServiceClient orderServiceClient;

    public void orchestrateDispatch(OrderCreatedEvent orderEvent) {
        log.info("Starting dispatch orchestration for orderId: {}", orderEvent.orderId());
        dispatchStrategy.dispatch(orderEvent, new HashSet<>());
    }

    public void handleDispatchRetry(VehicleAssignmentFailedEvent failedEvent) {
        log.warn("Handling dispatch retry for orderId: {} due to failure with vehicleId: {}",
                failedEvent.orderId(), failedEvent.vehicleId());

        try {
            OrderCreatedEvent originalOrder = orderServiceClient.getOrderDetails(failedEvent.orderId());

            Set<String> excludedVehicleIds = new HashSet<>();
            excludedVehicleIds.add(failedEvent.vehicleId());

            log.info("Retrying dispatch for orderId: {} with exclusion list: {}", originalOrder.orderId(), excludedVehicleIds);
            dispatchStrategy.dispatch(originalOrder, excludedVehicleIds);

        } catch (Exception e) {
            log.error("CRITICAL: Failed to re-fetch order details for orderId {} during retry. Aborting dispatch for this order.", failedEvent.orderId(), e);
        }
    }
}

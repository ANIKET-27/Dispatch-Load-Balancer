package com.example.dispatch_system.dispatch_service.events.consumer;

import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import com.example.dispatch_system.dispatch_service.dto.VehicleAssignmentFailedEvent;
import com.example.dispatch_system.dispatch_service.service.DispatchOrchestratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DispatchEventConsumer {

    private final DispatchOrchestratorService orchestratorService;

    @RabbitListener(queues = "order.created.queue")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId: {}", event.orderId());
        orchestratorService.orchestrateDispatch(event);
    }

    @RabbitListener(queues = "vehicle.assignment.failed.queue")
    public void handleAssignmentFailed(VehicleAssignmentFailedEvent event) {
        log.info("Received VehicleAssignmentFailedEvent for orderId: {}", event.orderId());
        orchestratorService.handleDispatchRetry(event);
    }
}


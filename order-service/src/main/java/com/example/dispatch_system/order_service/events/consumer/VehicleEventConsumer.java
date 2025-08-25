package com.example.dispatch_system.order_service.events.consumer;

import com.example.dispatch_system.order_service.events.dto.VehicleAssignedEvent;
import com.example.dispatch_system.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehicleEventConsumer {

    private final OrderService orderService;

    @RabbitListener(queues = "vehicle.assigned.queue")
    public void handleVehicleAssigned(VehicleAssignedEvent event) {
        log.info("Received VehicleAssignedEvent for orderId: {}", event.orderId());
        try {
            orderService.handleVehicleAssigned(event);
        } catch (Exception e) {
            log.error("Error handling VehicleAssignedEvent for orderId: {}", event.orderId(), e);
        }
    }
}

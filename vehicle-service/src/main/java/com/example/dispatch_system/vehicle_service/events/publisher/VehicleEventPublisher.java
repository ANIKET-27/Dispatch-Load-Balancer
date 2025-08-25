package com.example.dispatch_system.vehicle_service.events.publisher;

import com.example.dispatch_system.vehicle_service.config.RabbitMQConfig;
import com.example.dispatch_system.vehicle_service.events.dto.VehicleAssignedEvent;
import com.example.dispatch_system.vehicle_service.events.dto.VehicleAssignmentFailedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishVehicleAssigned(String orderId, String vehicleId) {
        VehicleAssignedEvent event = new VehicleAssignedEvent(orderId, vehicleId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.VEHICLE_EVENTS_EXCHANGE, "vehicle.assigned", event);
    }

    public void publishVehicleAssignmentFailed(String orderId, String vehicleId, String reason) {
        VehicleAssignmentFailedEvent event = new VehicleAssignmentFailedEvent(orderId, vehicleId, reason);
        rabbitTemplate.convertAndSend(RabbitMQConfig.VEHICLE_EVENTS_EXCHANGE, "vehicle.assignment.failed", event);
    }
}

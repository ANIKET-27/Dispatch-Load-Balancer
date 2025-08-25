package com.example.dispatch_system.dispatch_service.events.publisher;

import com.example.dispatch_system.dispatch_service.config.RabbitMQConfig;
import com.example.dispatch_system.dispatch_service.dto.AssignVehicleCommand;
import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import com.example.dispatch_system.dispatch_service.dto.VehicleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DispatchEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishAssignVehicleCommand(OrderCreatedEvent order, VehicleDto vehicle) {
        AssignVehicleCommand command = new AssignVehicleCommand(
                order.orderId(),
                vehicle.vehicleId(),
                vehicle.version(),
                order.packageWeight(),
                order.latitude(),
                order.longitude()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.DISPATCH_COMMANDS_EXCHANGE, "dispatch.assign", command);
    }
}


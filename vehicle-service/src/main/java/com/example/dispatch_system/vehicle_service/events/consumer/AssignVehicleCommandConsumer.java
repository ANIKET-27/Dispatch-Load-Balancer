package com.example.dispatch_system.vehicle_service.events.consumer;

import com.example.dispatch_system.vehicle_service.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AssignVehicleCommandConsumer {

    private final VehicleService vehicleService;

    @RabbitListener(queues = "dispatch.assign.queue")
    public void handleAssignmentCommand(AssignVehicleCommand command) {
        log.info("Received AssignVehicleCommand for orderId: {} and vehicleId: {}", command.orderId(), command.vehicleId());
        try {
            vehicleService.attemptAssignment(command);
        } catch (Exception e) {
            log.error("Error processing assignment for orderId: {}", command.orderId(), e);
        }
    }
}


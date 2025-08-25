package com.example.dispatch_system.order_service.events.publisher;

import com.example.dispatch_system.order_service.config.RabbitMQConfig;
import com.example.dispatch_system.order_service.events.dto.OrderCreatedEvent;
import com.example.dispatch_system.order_service.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreatedEvent(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                order.getOrderId(),
                order.getLatitude(),
                order.getLongitude(),
                order.getPackageWeight(),
                order.getPriority()
        );

        log.info("Publishing OrderCreatedEvent for orderId: {} with priority: {}", event.orderId(), event.priority().getValue());

        rabbitTemplate.convertAndSend(RabbitMQConfig.ORDERS_EXCHANGE, RabbitMQConfig.ORDER_CREATED_ROUTING_KEY, event, message -> {
            message.getMessageProperties().setPriority(order.getPriority().getValue());
            return message;
        });
    }
}


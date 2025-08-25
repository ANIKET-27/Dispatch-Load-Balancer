package com.example.dispatch_system.dispatch_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDERS_EXCHANGE = "order.events";
    public static final String DISPATCH_COMMANDS_EXCHANGE = "dispatch.commands";
    public static final String VEHICLE_EVENTS_EXCHANGE = "vehicle.events";

    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    public static final String VEHICLE_ASSIGNMENT_FAILED_ROUTING_KEY = "vehicle.assignment.failed";

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(ORDERS_EXCHANGE);
    }

    @Bean
    public TopicExchange dispatchCommandsExchange() {
        return new TopicExchange(DISPATCH_COMMANDS_EXCHANGE);
    }

    @Bean
    public TopicExchange vehicleEventsExchange() {
        return new TopicExchange(VEHICLE_EVENTS_EXCHANGE);
    }

    @Bean
    public Queue orderCreatedQueue() {
        // This is the PRIORITY QUEUE
        return QueueBuilder.durable("order.created.queue")
                .withArgument("x-max-priority", 10)
                .build();
    }

    @Bean
    public Queue vehicleAssignmentFailedQueue() {
        return new Queue("vehicle.assignment.failed.queue");
    }

    @Bean
    public Binding orderCreatedBinding(Queue orderCreatedQueue, TopicExchange ordersExchange) {
        return BindingBuilder.bind(orderCreatedQueue).to(ordersExchange).with(ORDER_CREATED_ROUTING_KEY);
    }

    @Bean
    public Binding vehicleAssignmentFailedBinding(Queue vehicleAssignmentFailedQueue, TopicExchange vehicleEventsExchange) {
        return BindingBuilder.bind(vehicleAssignmentFailedQueue).to(vehicleEventsExchange).with(VEHICLE_ASSIGNMENT_FAILED_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(producerJackson2MessageConverter());
        return rabbitTemplate;
    }
}


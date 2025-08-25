package com.example.dispatch_system.vehicle_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String DISPATCH_COMMANDS_EXCHANGE = "dispatch.commands";
    public static final String VEHICLE_EVENTS_EXCHANGE = "vehicle.events";
    public static final String ASSIGN_VEHICLE_ROUTING_KEY = "dispatch.assign";

    @Bean
    public TopicExchange dispatchCommandsExchange() {
        return new TopicExchange(DISPATCH_COMMANDS_EXCHANGE);
    }

    @Bean
    public TopicExchange vehicleEventsExchange() {
        return new TopicExchange(VEHICLE_EVENTS_EXCHANGE);
    }

    @Bean
    public Queue assignVehicleQueue() {
        return new Queue("dispatch.assign.queue");
    }

    @Bean
    public Binding assignVehicleBinding(Queue assignVehicleQueue, TopicExchange dispatchCommandsExchange) {
        return BindingBuilder.bind(assignVehicleQueue).to(dispatchCommandsExchange).with(ASSIGN_VEHICLE_ROUTING_KEY);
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



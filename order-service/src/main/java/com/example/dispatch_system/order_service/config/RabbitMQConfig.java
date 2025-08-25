package com.example.dispatch_system.order_service.config;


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

    public static final String ORDERS_EXCHANGE = "order.events";
    public static final String VEHICLE_EVENTS_EXCHANGE = "vehicle.events";
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    public static final String VEHICLE_ASSIGNED_ROUTING_KEY = "vehicle.assigned";

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(ORDERS_EXCHANGE);
    }

    @Bean
    public TopicExchange vehicleEventsExchange() {
        return new TopicExchange(VEHICLE_EVENTS_EXCHANGE);
    }

    @Bean
    public Queue vehicleAssignedQueue() {
        return new Queue("vehicle.assigned.queue");
    }

    @Bean
    public Binding vehicleAssignedBinding(Queue vehicleAssignedQueue, TopicExchange vehicleEventsExchange) {
        return BindingBuilder.bind(vehicleAssignedQueue).to(vehicleEventsExchange).with(VEHICLE_ASSIGNED_ROUTING_KEY);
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
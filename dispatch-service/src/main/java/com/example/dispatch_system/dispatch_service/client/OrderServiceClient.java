package com.example.dispatch_system.dispatch_service.client;

import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ORDER-SERVICE")
public interface OrderServiceClient {
    @GetMapping("/api/dispatch/orders/{orderId}/details")
    OrderCreatedEvent getOrderDetails(@PathVariable("orderId") String orderId);
}

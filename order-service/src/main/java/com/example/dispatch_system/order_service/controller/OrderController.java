package com.example.dispatch_system.order_service.controller;

import com.example.dispatch_system.order_service.dto.DispatchPlanResponse;
import com.example.dispatch_system.order_service.dto.OrderDto;
import com.example.dispatch_system.order_service.service.DispatchPlanService;
import com.example.dispatch_system.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final DispatchPlanService dispatchPlanService;

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> createOrders(@Valid @RequestBody Map<String, List<OrderDto>> request) {
        orderService.createOrders(request.get("orders"));
        Map<String, String> response = Collections.singletonMap("message", "Delivery orders accepted.");
        return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
    }

    @GetMapping("/plan")
    public ResponseEntity<DispatchPlanResponse> getDispatchPlan() {
        return ResponseEntity.ok(dispatchPlanService.getDispatchPlan());
    }

    @GetMapping("/orders/{orderId}/details")
    public ResponseEntity<OrderDto> getOrderDetails(@PathVariable String orderId) {
        OrderDto orderDetails = orderService.findOrderById(orderId);
        return ResponseEntity.ok(orderDetails);
    }
}

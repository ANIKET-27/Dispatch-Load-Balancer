package com.example.dispatch_system.order_service.service;

import com.example.dispatch_system.order_service.dto.OrderDto;
import com.example.dispatch_system.order_service.events.dto.VehicleAssignedEvent;
import com.example.dispatch_system.order_service.events.publisher.OrderEventPublisher;
import com.example.dispatch_system.order_service.exception.OrderNotFoundException;
import com.example.dispatch_system.order_service.model.Order;
import com.example.dispatch_system.order_service.model.OrderStatus;
import com.example.dispatch_system.order_service.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;

    @Transactional
    public void createOrders(List<OrderDto> orderDtos) {
        List<Order> orders = orderDtos.stream().map(this::mapToEntity).collect(Collectors.toList());
        orderRepository.saveAll(orders);
        orders.forEach(eventPublisher::publishOrderCreatedEvent);
    }

    @Transactional
    public void handleVehicleAssigned(VehicleAssignedEvent event) {
        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + event.orderId()));

        order.setStatus(OrderStatus.ASSIGNED);
        order.setAssignedVehicleId(event.vehicleId());
        orderRepository.save(order);
    }

    private Order mapToEntity(OrderDto dto) {
        return Order.builder()
                .orderId(dto.orderId())
                .latitude(dto.latitude())
                .longitude(dto.longitude())
                .address(dto.address())
                .packageWeight(dto.packageWeight())
                .priority(dto.priority())
                .status(OrderStatus.PENDING_DISPATCH)
                .build();
    }

    private OrderDto mapToDto(Order entity) {
        return new OrderDto(
                entity.getOrderId(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getAddress(),
                entity.getPackageWeight(),
                entity.getPriority()
        );
    }

    public OrderDto findOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .map(this::mapToDto)
                .orElseThrow(() -> {
                    return new OrderNotFoundException("Order not found with id=" + orderId);
                });
    }
}


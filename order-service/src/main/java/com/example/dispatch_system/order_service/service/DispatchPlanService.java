package com.example.dispatch_system.order_service.service;

import com.example.dispatch_system.order_service.client.VehicleServiceClient;
import com.example.dispatch_system.order_service.dto.DispatchPlanResponse;
import com.example.dispatch_system.order_service.dto.VehiclePlanDto;
import com.example.dispatch_system.order_service.dto.VehicleInfoDto;
import com.example.dispatch_system.order_service.model.Order;
import com.example.dispatch_system.order_service.model.OrderStatus;
import com.example.dispatch_system.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DispatchPlanService {

    private final OrderRepository orderRepository;
    private final VehicleServiceClient vehicleServiceClient;

    public DispatchPlanResponse getDispatchPlan() {
        List<Order> assignedOrders = orderRepository.findByStatus(OrderStatus.ASSIGNED);

        Map<String, List<Order>> ordersByVehicle = assignedOrders.stream()
                .collect(Collectors.groupingBy(Order::getAssignedVehicleId));

        Set<String> vehicleIds = ordersByVehicle.keySet();
        if (vehicleIds.isEmpty()) {
            return new DispatchPlanResponse(List.of());
        }

        Map<String, VehicleInfoDto> vehicleStates = vehicleServiceClient.getVehicleStates(vehicleIds).stream()
                .collect(Collectors.toMap(VehicleInfoDto::vehicleId, state -> state));

        List<VehiclePlanDto> vehiclePlans = ordersByVehicle.entrySet().stream()
                .map(entry -> {
                    String vehicleId = entry.getKey();
                    List<Order> orders = entry.getValue();
                    VehicleInfoDto state = vehicleStates.get(vehicleId);

                    return new VehiclePlanDto(
                            vehicleId,
                            state != null ? state.totalLoad() : 0.0,
                            state != null ? String.format("%.2f km", state.totalDistance()) : "0.00 km",
                            orders
                    );
                }).collect(Collectors.toList());

        return new DispatchPlanResponse(vehiclePlans);
    }
}



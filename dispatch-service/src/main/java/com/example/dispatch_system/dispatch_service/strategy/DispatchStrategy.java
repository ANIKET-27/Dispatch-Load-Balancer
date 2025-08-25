package com.example.dispatch_system.dispatch_service.strategy;

import com.example.dispatch_system.dispatch_service.dto.OrderCreatedEvent;
import java.util.Set;

public interface DispatchStrategy {
    void dispatch(OrderCreatedEvent order, Set<String> excludedVehicleIds);
}


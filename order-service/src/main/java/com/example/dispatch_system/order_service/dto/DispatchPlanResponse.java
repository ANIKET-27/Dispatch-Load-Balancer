package com.example.dispatch_system.order_service.dto;


import java.util.List;

public record DispatchPlanResponse(List<VehiclePlanDto> dispatchPlan) {}

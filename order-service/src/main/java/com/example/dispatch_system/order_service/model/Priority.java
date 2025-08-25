package com.example.dispatch_system.order_service.model;


public enum Priority {
    LOW(1), MEDIUM(5), HIGH(10);

    private final int value;

    Priority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}


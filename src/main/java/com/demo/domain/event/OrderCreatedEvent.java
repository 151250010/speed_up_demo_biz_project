package com.demo.domain.event;

import com.demo.domain.model.OrderStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderCreatedEvent implements OrderDomainEvent {
    private final String orderId;
    private final OrderStatus status;
    private final LocalDateTime timestamp;

    public OrderCreatedEvent(String orderId, OrderStatus status) {
        this.orderId = orderId;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }
}

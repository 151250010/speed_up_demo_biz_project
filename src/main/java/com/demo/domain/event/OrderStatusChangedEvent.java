package com.demo.domain.event;

import com.demo.domain.model.OrderStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderStatusChangedEvent implements OrderDomainEvent {
    private final String orderId;
    private final OrderStatus fromStatus;
    private final OrderStatus toStatus;
    private final LocalDateTime timestamp;

    public OrderStatusChangedEvent(String orderId, OrderStatus fromStatus, OrderStatus toStatus) {
        this.orderId = orderId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.timestamp = LocalDateTime.now();
    }
}

package com.demo.domain.model;

import com.demo.domain.event.OrderCreatedEvent;
import com.demo.domain.event.OrderDomainEvent;
import com.demo.domain.event.OrderStatusChangedEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Order {

    private Long id;
    private String orderId;
    private Long userId;
    private BigDecimal amount;
    private OrderStatus status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private final List<OrderDomainEvent> domainEvents = new ArrayList<>();

    private Order() {}

    /**
     * 从数据库重建聚合根（不发布事件）
     */
    public static Order restore(Long id, String orderId, Long userId, BigDecimal amount,
                                 OrderStatus status, LocalDateTime createTime, LocalDateTime updateTime) {
        Order order = new Order();
        order.id = id;
        order.orderId = orderId;
        order.userId = userId;
        order.amount = amount;
        order.status = status;
        order.createTime = createTime;
        order.updateTime = updateTime;
        return order;
    }

    public static Order create(String orderId, Long userId, BigDecimal amount) {
        Order order = new Order();
        order.orderId = orderId;
        order.userId = userId;
        order.amount = amount;
        order.status = OrderStatus.CREATED;
        order.createTime = LocalDateTime.now();
        order.updateTime = LocalDateTime.now();

        order.domainEvents.add(new OrderCreatedEvent(order.orderId, order.status));
        return order;
    }

    public void pay() {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("Order can only be paid when CREATED");
        }
        OrderStatus previous = this.status;
        this.status = OrderStatus.PAID;
        this.updateTime = LocalDateTime.now();
        this.domainEvents.add(new OrderStatusChangedEvent(this.orderId, previous, this.status));
    }

    public void ship() {
        if (this.status != OrderStatus.PAID) {
            throw new IllegalStateException("Order can only be shipped when PAID");
        }
        OrderStatus previous = this.status;
        this.status = OrderStatus.SHIPPED;
        this.updateTime = LocalDateTime.now();
        this.domainEvents.add(new OrderStatusChangedEvent(this.orderId, previous, this.status));
    }

    public void complete() {
        if (this.status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order can only be completed when SHIPPED");
        }
        OrderStatus previous = this.status;
        this.status = OrderStatus.COMPLETED;
        this.updateTime = LocalDateTime.now();
        this.domainEvents.add(new OrderStatusChangedEvent(this.orderId, previous, this.status));
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}

package com.demo.infrastructure.mq;

import com.demo.domain.event.OrderCreatedEvent;
import com.demo.domain.event.OrderStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 链路1: 监听 Spring 领域事件（AFTER_COMMIT），序列化后发送到 RocketMQ → Doris
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final RocketMQProducer rocketMQProducer;
    private final RocketMQEventSerializer eventSerializer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("OrderCreatedEvent received AFTER_COMMIT: orderId={}", event.getOrderId());
        String message = eventSerializer.serialize(event);
        rocketMQProducer.sendOrderEvent(event.getOrderId(), message);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info("OrderStatusChangedEvent received AFTER_COMMIT: orderId={}, from={}, to={}",
                event.getOrderId(), event.getFromStatus(), event.getToStatus());
        String message = eventSerializer.serialize(event);
        rocketMQProducer.sendOrderEvent(event.getOrderId(), message);
    }
}

package com.demo.infrastructure.mq;

import com.demo.domain.event.OrderCreatedEvent;
import com.demo.domain.event.OrderStatusChangedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 将领域事件序列化为 RocketMQ 消息
 */
@Slf4j
@Component
public class RocketMQEventSerializer {

    private final ObjectMapper objectMapper;

    @Value("${app.mq.topic.order-event:ORDER_EVENT_TOPIC}")
    private String orderEventTopic;

    public RocketMQEventSerializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public String serialize(OrderCreatedEvent event) {
        Map<String, Object> message = new HashMap<>();
        message.put("eventType", "OrderCreated");
        message.put("orderId", event.getOrderId());
        message.put("status", event.getStatus().getCode());
        message.put("timestamp", event.getTimestamp());
        return toJson(message);
    }

    public String serialize(OrderStatusChangedEvent event) {
        Map<String, Object> message = new HashMap<>();
        message.put("eventType", "OrderStatusChanged");
        message.put("orderId", event.getOrderId());
        message.put("fromStatus", event.getFromStatus().getCode());
        message.put("toStatus", event.getToStatus().getCode());
        message.put("status", event.getToStatus().getCode()); // 当前状态
        message.put("timestamp", event.getTimestamp());
        return toJson(message);
    }

    public String getTopic() {
        return orderEventTopic;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event to JSON", e);
        }
    }
}

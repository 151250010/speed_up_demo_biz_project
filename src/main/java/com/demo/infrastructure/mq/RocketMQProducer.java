package com.demo.infrastructure.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

/**
 * 链路1: 将序列化后的领域事件发送到 RocketMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMQProducer {

    private final RocketMQTemplate rocketMQTemplate;
    private final RocketMQEventSerializer eventSerializer;

    public void sendOrderEvent(String orderId, String serializedMessage) {
        log.info("Sending order event to MQ: topic={}, orderId={}",
                eventSerializer.getTopic(), orderId);
        rocketMQTemplate.syncSend(eventSerializer.getTopic(), serializedMessage);
    }
}

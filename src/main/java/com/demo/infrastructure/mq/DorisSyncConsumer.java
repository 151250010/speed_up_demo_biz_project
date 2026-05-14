package com.demo.infrastructure.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 链路1 消费者: 消费 RocketMQ 中的订单事件，写入 Doris
 * Doris 使用 UNIQUE KEY(order_id) 保证幂等
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "${app.mq.topic.order-event:ORDER_EVENT_TOPIC}",
        consumerGroup = "${app.mq.consumer-group.doris-sync:DORIS_SYNC_GROUP}"
)
public class DorisSyncConsumer implements RocketMQListener<String> {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate dorisJdbcTemplate;

    public DorisSyncConsumer(@org.springframework.beans.factory.annotation.Qualifier("dorisDataSource") DataSource dorisDataSource) {
        this.dorisJdbcTemplate = new JdbcTemplate(dorisDataSource);
    }

    @Override
    public void onMessage(String message) {
        log.info("DorisSyncConsumer received: {}", message);
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            String eventType = (String) event.get("eventType");

            if ("OrderCreated".equals(eventType) || "OrderStatusChanged".equals(eventType)) {
                upsertOrderToDoris(event);
            }
        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
            throw new RuntimeException("Message processing failed", e);
        }
    }

    /**
     * Doris UNIQUE KEY 自动 UPSERT，不需要 ON DUPLICATE KEY
     */
    private void upsertOrderToDoris(Map<String, Object> event) {
        String sql = "INSERT INTO dwd_order (order_id, id, user_id, amount, status, create_time, update_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Long id = toLong(event.get("id"));
        if (id == null) id = 0L; // Default when id not in event
        String orderId = (String) event.get("orderId");
        Long userId = toLong(event.get("userId"));
        Double amountDouble = toDouble(event.get("amount"));
        BigDecimal amount = amountDouble != null ? BigDecimal.valueOf(amountDouble) : null;
        Integer status = toInt(event.get("status"));
        LocalDateTime now = LocalDateTime.now();

        dorisJdbcTemplate.update(sql, orderId, id, userId, amount, status, now, now);
        log.info("Upserted order to Doris: orderId={}", orderId);
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Long) return (Long) val;
        if (val instanceof Integer) return ((Integer) val).longValue();
        if (val instanceof Number) return ((Number) val).longValue();
        return Long.parseLong(val.toString());
    }

    private Integer toInt(Object val) {
        if (val == null) return null;
        if (val instanceof Integer) return (Integer) val;
        if (val instanceof Number) return ((Number) val).intValue();
        return Integer.parseInt(val.toString());
    }

    private Double toDouble(Object val) {
        if (val == null) return null;
        if (val instanceof Double) return (Double) val;
        if (val instanceof Number) return ((Number) val).doubleValue();
        return Double.parseDouble(val.toString());
    }
}

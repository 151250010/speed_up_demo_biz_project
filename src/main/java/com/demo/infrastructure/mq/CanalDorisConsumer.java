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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 链路2 消费者: 消费 Canal 解析 binlog 后发送到 MQ 的消息，写入 Doris（兜底链路）
 * Doris UNIQUE KEY(order_id) 保证消费幂等
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "${app.mq.topic.cdc-order:CDC_ORDER_TOPIC}",
        consumerGroup = "${app.mq.consumer-group.cdc-sync:CDC_SYNC_GROUP}"
)
public class CanalDorisConsumer implements RocketMQListener<String> {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate dorisJdbcTemplate;

    public CanalDorisConsumer(@org.springframework.beans.factory.annotation.Qualifier("dorisDataSource") DataSource dorisDataSource) {
        this.dorisJdbcTemplate = new JdbcTemplate(dorisDataSource);
    }

    @Override
    public void onMessage(String message) {
        log.info("CanalDorisConsumer received: {}", message);
        try {
            Map<String, Object> canalMessage = objectMapper.readValue(message, Map.class);

            // Canal 消息格式: {data: [{...}], type: "INSERT"/"UPDATE"/"DELETE", table: "order"}
            @SuppressWarnings("unchecked")
            List<Map<String, String>> dataList = (List<Map<String, String>>) canalMessage.get("data");
            String eventType = (String) canalMessage.get("type");

            if (dataList == null || dataList.isEmpty()) {
                log.warn("Empty data list from Canal message");
                return;
            }

            for (Map<String, String> row : dataList) {
                if ("INSERT".equalsIgnoreCase(eventType) || "UPDATE".equalsIgnoreCase(eventType)) {
                    upsertOrderToDoris(row);
                } else if ("DELETE".equalsIgnoreCase(eventType)) {
                    // Doris 一般不处理删除，根据业务需求决定
                    log.info("Ignoring DELETE event for orderId={}", row.get("order_id"));
                }
            }
        } catch (Exception e) {
            log.error("Failed to process Canal message: {}", message, e);
            throw new RuntimeException("Canal message processing failed", e);
        }
    }

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Doris UNIQUE KEY 自动 UPSERT，保证幂等
     */
    private void upsertOrderToDoris(Map<String, String> row) {
        String sql = "INSERT INTO dwd_order (order_id, id, user_id, amount, status, create_time, update_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Long id = row.get("id") != null ? Long.parseLong(row.get("id")) : 0L;
        String orderId = row.get("order_id");
        Long userId = row.get("user_id") != null ? Long.parseLong(row.get("user_id")) : null;
        BigDecimal amount = row.get("amount") != null ? new BigDecimal(row.get("amount")) : null;
        Integer status = row.get("status") != null ? Integer.parseInt(row.get("status")) : null;
        LocalDateTime createTime = row.get("create_time") != null ? LocalDateTime.parse(row.get("create_time"), DT_FMT) : null;
        LocalDateTime updateTime = row.get("update_time") != null ? LocalDateTime.parse(row.get("update_time"), DT_FMT) : null;

        dorisJdbcTemplate.update(sql, orderId, id, userId, amount, status, createTime, updateTime);
        log.info("Upserted order to Doris (CDC): orderId={}", orderId);
    }
}

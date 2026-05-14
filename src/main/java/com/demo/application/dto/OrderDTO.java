package com.demo.application.dto;

import com.demo.domain.model.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private Long id;
    private String orderId;
    private Long userId;
    private BigDecimal amount;
    private OrderStatus status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

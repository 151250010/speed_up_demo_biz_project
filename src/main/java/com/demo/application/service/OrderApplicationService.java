package com.demo.application.service;

import com.demo.application.dto.CreateOrderCmd;
import com.demo.application.dto.OrderDTO;
import com.demo.domain.event.OrderDomainEvent;
import com.demo.domain.model.Order;
import com.demo.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderDTO createOrder(CreateOrderCmd cmd) {
        String orderId = UUID.randomUUID().toString().replace("-", "");
        Order order = Order.create(orderId, cmd.getUserId(), cmd.getAmount());
        orderRepository.save(order);
        publishEvents(order);
        return toDTO(order);
    }

    @Transactional
    public OrderDTO payOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.pay();
        orderRepository.save(order);
        publishEvents(order);
        return toDTO(order);
    }

    @Transactional
    public OrderDTO shipOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.ship();
        orderRepository.save(order);
        publishEvents(order);
        return toDTO(order);
    }

    @Transactional
    public OrderDTO completeOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.complete();
        orderRepository.save(order);
        publishEvents(order);
        return toDTO(order);
    }

    public OrderDTO getOrder(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .map(this::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    private void publishEvents(Order order) {
        for (OrderDomainEvent event : order.getDomainEvents()) {
            log.info("Publishing domain event: {}", event.getClass().getSimpleName());
            eventPublisher.publishEvent(event);
        }
        order.clearDomainEvents();
    }

    private OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderId(order.getOrderId());
        dto.setUserId(order.getUserId());
        dto.setAmount(order.getAmount());
        dto.setStatus(order.getStatus());
        dto.setCreateTime(order.getCreateTime());
        dto.setUpdateTime(order.getUpdateTime());
        return dto;
    }
}

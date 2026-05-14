package com.demo.interfaces.rpc;

import com.demo.application.dto.CreateOrderCmd;
import com.demo.application.dto.OrderDTO;
import com.demo.application.service.OrderApplicationService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;

/**
 * Dubbo RPC 接口实现
 */
@DubboService
@RequiredArgsConstructor
public class OrderDubboServiceImpl implements OrderDubboService {

    private final OrderApplicationService orderApplicationService;

    @Override
    public OrderDTO createOrder(CreateOrderCmd cmd) {
        return orderApplicationService.createOrder(cmd);
    }

    @Override
    public OrderDTO payOrder(String orderId) {
        return orderApplicationService.payOrder(orderId);
    }

    @Override
    public OrderDTO shipOrder(String orderId) {
        return orderApplicationService.shipOrder(orderId);
    }

    @Override
    public OrderDTO completeOrder(String orderId) {
        return orderApplicationService.completeOrder(orderId);
    }

    @Override
    public OrderDTO getOrder(String orderId) {
        return orderApplicationService.getOrder(orderId);
    }
}

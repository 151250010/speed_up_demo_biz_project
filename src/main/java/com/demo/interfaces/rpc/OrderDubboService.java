package com.demo.interfaces.rpc;

import com.demo.application.dto.CreateOrderCmd;
import com.demo.application.dto.OrderDTO;

/**
 * Dubbo RPC 接口定义
 */
public interface OrderDubboService {
    OrderDTO createOrder(CreateOrderCmd cmd);
    OrderDTO payOrder(String orderId);
    OrderDTO shipOrder(String orderId);
    OrderDTO completeOrder(String orderId);
    OrderDTO getOrder(String orderId);
}

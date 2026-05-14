package com.demo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.domain.model.Order;
import com.demo.domain.model.OrderStatus;
import com.demo.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderMapper orderMapper;

    @Override
    public void save(Order order) {
        OrderPO po = toPO(order);
        if (order.getId() == null) {
            orderMapper.insert(po);
            // 回填 ID
            OrderPO saved = orderMapper.selectOne(
                    new LambdaQueryWrapper<OrderPO>().eq(OrderPO::getOrderId, order.getOrderId()));
            if (saved != null) {
                setIdViaReflection(order, saved.getId());
            }
        } else {
            orderMapper.updateById(po);
        }
    }

    @Override
    public Optional<Order> findByOrderId(String orderId) {
        OrderPO po = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderPO>().eq(OrderPO::getOrderId, orderId));
        return Optional.ofNullable(po).map(this::toDomain);
    }

    private OrderPO toPO(Order order) {
        OrderPO po = new OrderPO();
        po.setId(order.getId());
        po.setOrderId(order.getOrderId());
        po.setUserId(order.getUserId());
        po.setAmount(order.getAmount());
        po.setStatus(order.getStatus().getCode());
        po.setCreateTime(order.getCreateTime());
        po.setUpdateTime(order.getUpdateTime());
        return po;
    }

    private Order toDomain(OrderPO po) {
        return Order.restore(
                po.getId(),
                po.getOrderId(),
                po.getUserId(),
                po.getAmount(),
                OrderStatus.of(po.getStatus()),
                po.getCreateTime(),
                po.getUpdateTime()
        );
    }

    private void setIdViaReflection(Order order, Long id) {
        try {
            var field = Order.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(order, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set order id", e);
        }
    }
}

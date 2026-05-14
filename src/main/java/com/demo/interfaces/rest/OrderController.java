package com.demo.interfaces.rest;

import com.demo.application.dto.CreateOrderCmd;
import com.demo.application.dto.OrderDTO;
import com.demo.application.service.OrderApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    @PostMapping("/create")
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody CreateOrderCmd cmd) {
        OrderDTO order = orderApplicationService.createOrder(cmd);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<OrderDTO> payOrder(@PathVariable String orderId) {
        OrderDTO order = orderApplicationService.payOrder(orderId);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{orderId}/ship")
    public ResponseEntity<OrderDTO> shipOrder(@PathVariable String orderId) {
        OrderDTO order = orderApplicationService.shipOrder(orderId);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<OrderDTO> completeOrder(@PathVariable String orderId) {
        OrderDTO order = orderApplicationService.completeOrder(orderId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable String orderId) {
        OrderDTO order = orderApplicationService.getOrder(orderId);
        return ResponseEntity.ok(order);
    }
}

package com.oms.controller;

import com.oms.service.OrderService;
import com.oms.dto.Order;
import com.oms.exception.OrderProcessingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    public final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<String> placeOrder(@RequestBody Order order) {
        if (order.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderProcessingException("Order amount must be greater then zero.");
        }

        orderService.submitOrder(order);
        return ResponseEntity.accepted().body("Order" + order.getOrderId() + "accepted for processing.");
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrder() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/anlytics/total-amount")
    public ResponseEntity<BigDecimal> getTotalAmount() {
        return ResponseEntity.ok(orderService.getTotalOrderAmount());
    }

    @GetMapping("/analytics/buy-vs-sell")
    public ResponseEntity<Map<Order.Side, Long>> getBuyVsSell() {
        return ResponseEntity.ok(orderService.getTotalBuyVsSell());
    }

    @GetMapping("/analytics/top-customer")
    public ResponseEntity<String> getTopCustomer() {
        return ResponseEntity.ok(orderService.getTopCustomer());
    }

    @GetMapping("/analytics/by-status")
    public ResponseEntity<Map<Order.Status, List<Order>>> getGroupByStatus() {
        return ResponseEntity.ok(orderService.getOrdersGroupedByStatus());
    }
}

package com.oms.controller;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("api/order/analytics/total-amount")
    BigDecimal getTotalAmount(@RequestHeader("Authorization") String token);

    @GetMapping("/api/orders/analytics/top-customer")
    String getTopCustomer(@RequestHeader("Authorization") String token);
}

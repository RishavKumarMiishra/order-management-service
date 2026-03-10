package com.oms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private OrderClient orderClient;

    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboardData(@RequestHeader("Authorization") String token) {
        BigDecimal totalAmount = orderClient.getTotalAmount(token);
        String topCustomer = orderClient.getTopCustomer(token);

        String report = String.format("DASHBOARD REPORT:\nTOTAL VOLUME: $\nTOP CUSTOMER: %s", totalAmount, topCustomer);
        return ResponseEntity.ok(report);
    }
}

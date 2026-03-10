package com.oms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId = UUID.randomUUID().toString();
    private String customerId;
    private Side side;
    private BigDecimal amount;
    private Status status = Status.Pending;
    private LocalDateTime timestamp = LocalDateTime.now();

    public enum Side {Buy, Sell};
    public enum Status {Pending, Processing, Completed, Failed};
}

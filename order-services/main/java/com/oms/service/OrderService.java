package com.oms.service;

import com.oms.exception.OrderProcessingException;
import com.oms.dto.Order;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final Map<String, Order> orderDatabase = new ConcurrentHashMap<>();

    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    private final Path logFilePath = Paths.get("order-logs.txt");

    public OrderService() {
        try {
            if ( (!Files.exists(logFilePath))) {
                Files.createFile(logFilePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize log file", e);
        }
    }

    public void submitOrder(Order order) {
        orderDatabase.put(order.getOrderId(), order);

        executorService.submit(() -> processOrder(order));
    }

    public void processOrder(Order order) {
        try {
            order.setStatus(Order.Status.Processing);

            if (order.getAmount().compareTo(new BigDecimal("1000000")) > 0) {
                throw new OrderProcessingException("Order amount exceeds maximum allowed limit.");
            }

            order.setStatus(Order.Status.Completed);
            logOrderToFile(order, "Success");
        } catch (OrderProcessingException e) {
            order.setStatus(Order.Status.Failed);
            logOrderToFile(order, "Failed: " + e.getMessage());
        }
    }

    private synchronized void logOrderToFile(Order order, String message) {
        String logEntry = String.format("[%s] Order: %s | Status %s | Node: %s%n", order.getTimestamp(), order.getOrderId(), order.getStatus(), message);
        try {
            Files.writeString(logFilePath, logEntry, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        }
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orderDatabase.values());
    }

    public BigDecimal getTotalOrderAmount() {
        return orderDatabase.values().stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Order.Side, Long> getTotalBuyVsSell() {
        return orderDatabase.values().stream()
                .collect(Collectors.groupingBy(Order::getSide, Collectors.counting()));
    }

    public String getTopCustomer() {
        return orderDatabase.values().stream()
                .collect(Collectors.groupingBy(Order::getCustomerId, Collectors.reducing(BigDecimal.ZERO, Order::getAmount, BigDecimal::add)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No customers found");
    }

    public Map<Order.Status, List<Order>> getOrdersGroupedByStatus() {
        return orderDatabase.values().stream()
                .collect(Collectors.groupingBy(Order::getStatus));
    }

    @PreDestroy
    public void shutDown() {
        executorService.shutdown();
    }
}

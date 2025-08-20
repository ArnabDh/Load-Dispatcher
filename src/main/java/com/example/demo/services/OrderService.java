package com.example.demo.services;

import com.example.demo.repositories.OrderRepo;
import com.example.demo.entities.OrderEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepo orderRepo;

    @Autowired
    public OrderService(OrderRepo orderRepo) {
        this.orderRepo = orderRepo;
    }

    public void saveOrders(List<OrderEntity> orders) {
        for (OrderEntity order : orders) {
            validateOrder(order);
        }
        orderRepo.saveAll(orders);
    }
    private void validateOrder(OrderEntity order) {
        // Order ID check
        if (order.getOrderId() == null || order.getOrderId().trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }

        // Latitude validation (-90 to 90)
        if (order.getLatitude() < -90 || order.getLatitude() > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }

        // Longitude validation (-180 to 180)
        if (order.getLongitude() < -180 || order.getLongitude() > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }

        // Address validation
        if (order.getAddress() == null || order.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be null or empty");
        }

        // Package weight validation
        if (order.getPackageWeight() <= 0) {
            throw new IllegalArgumentException("Package weight must be greater than 0");
        }

        // Priority validation
        if (order.getPriority() == null ) {
            throw new IllegalArgumentException("Priority must be HIGH, MEDIUM, or LOW");
        }
    }
}

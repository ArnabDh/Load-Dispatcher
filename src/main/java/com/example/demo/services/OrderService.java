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
        orderRepo.saveAll(orders);
    }
}

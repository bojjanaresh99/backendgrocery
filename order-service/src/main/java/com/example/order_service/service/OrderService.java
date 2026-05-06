package com.example.order_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.order_service.entity.Orders;
import com.example.order_service.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repository;

    // CREATE ORDER
    public Orders createOrder(Orders order) {

        order.setPaymentStatus("PAID");
        order.setOrderStatus("PLACED");

        return repository.save(order);
    }

    // USER ORDERS
    public List<Orders> getOrdersByUser(Long userId) {
        return repository.findByUserId(userId);
    }
    
    public List<Orders> getAllOrders() {
        return repository.findAll();
    }

    public Orders getOrderById(Long orderId) {
        return repository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order Not Found ❌"));
    }

    public void deleteOrder(Long orderId) {
        repository.deleteById(orderId);
    }
}
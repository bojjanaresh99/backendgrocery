package com.example.order_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.order_service.entity.Orders;

public interface OrderRepository
        extends JpaRepository<Orders, Long> {

    List<Orders> findByUserId(Long userId);
}
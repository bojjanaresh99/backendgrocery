package service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import entity.Order;
import repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repo;

    public Order create(Order order) {
        order.setStatus("PLACED");
        return repo.save(order);
    }

    public List<Order> getAll() {
        return repo.findAll();
    }
}
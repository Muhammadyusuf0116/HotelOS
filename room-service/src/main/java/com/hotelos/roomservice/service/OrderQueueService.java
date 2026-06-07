package com.hotelos.roomservice.service;

import com.hotelos.roomservice.model.Order;
import com.hotelos.roomservice.model.OrderStatus;
import com.hotelos.roomservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderQueueService {

    private final OrderRepository orderRepository;

    public OrderQueueService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getActiveOrdersQueue() {
        // Find orders that are not delivered yet, sorted by id (FIFO)
        List<Order> activeOrders = orderRepository.findByStatus(OrderStatus.RECEIVED);
        activeOrders.addAll(orderRepository.findByStatus(OrderStatus.PREPARING));
        activeOrders.addAll(orderRepository.findByStatus(OrderStatus.DELIVERING));
        return activeOrders;
    }
}

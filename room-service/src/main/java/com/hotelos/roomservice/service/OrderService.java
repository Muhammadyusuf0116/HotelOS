package com.hotelos.roomservice.service;

import com.hotelos.roomservice.config.RabbitMQConfig;
import com.hotelos.roomservice.model.Order;
import com.hotelos.roomservice.model.OrderStatus;
import com.hotelos.roomservice.repository.OrderRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;

    public OrderService(OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public Order createOrder(Order order) {
        order.setStatus(OrderStatus.RECEIVED);
        order.calculateTotal();
        Order savedOrder = orderRepository.save(order);
        System.out.println("OrderService: Created Order ID: " + savedOrder.getId());
        return savedOrder;
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus targetStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.setStatus(targetStatus);
        Order savedOrder = orderRepository.save(order);

        // Publish event to broker
        publishOrderStatusEvent(savedOrder);

        return savedOrder;
    }

    private void publishOrderStatusEvent(Order order) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("orderId", order.getId());
        payload.put("roomId", order.getRoomId());
        payload.put("status", order.getStatus().name());
        payload.put("totalCharge", order.getTotalAmount());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "room.service.status",
                payload
        );
        System.out.println("OrderService: Published room.service.status update -> " + payload);
    }
}

package com.hotelos.reception.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "hotelos.exchange";
    
    public static final String RECEPTION_HOUSEKEEPING_QUEUE = "reception.housekeeping.queue";
    public static final String RECEPTION_ORDERS_QUEUE = "reception.orders.queue";
    public static final String RECEPTION_MAINTENANCE_QUEUE = "reception.maintenance.queue";
    public static final String MAINTENANCE_ISSUES_QUEUE = "maintenance.issues.queue";
    public static final String ROOMSERVICE_ORDERS_QUEUE = "roomservice.orders.queue";

    @Bean
    public TopicExchange hotelosExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue receptionHousekeepingQueue() {
        return new Queue(RECEPTION_HOUSEKEEPING_QUEUE, true);
    }

    @Bean
    public Queue receptionOrdersQueue() {
        return new Queue(RECEPTION_ORDERS_QUEUE, true);
    }

    @Bean
    public Queue receptionMaintenanceQueue() {
        return new Queue(RECEPTION_MAINTENANCE_QUEUE, true);
    }

    @Bean
    public Queue maintenanceIssuesQueue() {
        return new Queue(MAINTENANCE_ISSUES_QUEUE, true);
    }

    @Bean
    public Queue roomserviceOrdersQueue() {
        return new Queue(ROOMSERVICE_ORDERS_QUEUE, true);
    }

    @Bean
    public Binding bindingReceptionHousekeeping(Queue receptionHousekeepingQueue, TopicExchange hotelosExchange) {
        // Bind to all room status updates from housekeeping
        return BindingBuilder.bind(receptionHousekeepingQueue).to(hotelosExchange).with("room.status.*");
    }

    @Bean
    public Binding bindingReceptionOrders(Queue receptionOrdersQueue, TopicExchange hotelosExchange) {
        return BindingBuilder.bind(receptionOrdersQueue).to(hotelosExchange).with("room.service.status");
    }

    @Bean
    public Binding bindingReceptionMaintenance(Queue receptionMaintenanceQueue, TopicExchange hotelosExchange) {
        // Bind to maintenance status changes
        return BindingBuilder.bind(receptionMaintenanceQueue).to(hotelosExchange).with("room.status.changed");
    }

    @Bean
    public Binding bindingMaintenanceIssues(Queue maintenanceIssuesQueue, TopicExchange hotelosExchange) {
        return BindingBuilder.bind(maintenanceIssuesQueue).to(hotelosExchange).with("maintenance.reported");
    }

    @Bean
    public Binding bindingRoomserviceOrders(Queue roomserviceOrdersQueue, TopicExchange hotelosExchange) {
        return BindingBuilder.bind(roomserviceOrdersQueue).to(hotelosExchange).with("order.created");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

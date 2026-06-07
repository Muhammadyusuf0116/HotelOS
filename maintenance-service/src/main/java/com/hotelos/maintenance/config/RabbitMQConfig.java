package com.hotelos.maintenance.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "hotelos.exchange";
    public static final String MAINTENANCE_ISSUES_QUEUE = "maintenance.issues.queue";

    @Bean
    public TopicExchange hotelosExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue maintenanceIssuesQueue() {
        return new Queue(MAINTENANCE_ISSUES_QUEUE, true);
    }

    @Bean
    public Binding bindingMaintenanceIssues(Queue maintenanceIssuesQueue, TopicExchange hotelosExchange) {
        return BindingBuilder.bind(maintenanceIssuesQueue).to(hotelosExchange).with("maintenance.reported");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

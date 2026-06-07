package com.hotelos.housekeeping.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "hotelos.exchange";
    public static final String HOUSEKEEPING_VACATED_QUEUE = "housekeeping.vacated.queue";

    @Bean
    public TopicExchange hotelosExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue housekeepingVacatedQueue() {
        return new Queue(HOUSEKEEPING_VACATED_QUEUE, true);
    }

    @Bean
    public Binding bindingHousekeepingVacated(Queue housekeepingVacatedQueue, TopicExchange hotelosExchange) {
        return BindingBuilder.bind(housekeepingVacatedQueue).to(hotelosExchange).with("room.vacated");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

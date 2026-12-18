package com.example.orderservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true", matchIfMissing = true)
public class RabbitMQConfig {

    @Bean
    DirectExchange salesEventsExchange() {
        return new DirectExchange(RabbitMQNames.EXCHANGE, true, false);
    }

    @Bean
    DirectExchange salesDeadLetterExchange() {
        return new DirectExchange(RabbitMQNames.DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue emailQueue() {
        return QueueBuilder.durable(RabbitMQNames.EMAIL_QUEUE)
                .deadLetterExchange(RabbitMQNames.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(RabbitMQNames.EMAIL_DEAD_LETTER_KEY)
                .build();
    }

    @Bean
    Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(RabbitMQNames.EMAIL_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding emailDeadLetterBinding(Queue emailDeadLetterQueue, DirectExchange salesDeadLetterExchange) {
        return BindingBuilder.bind(emailDeadLetterQueue)
                .to(salesDeadLetterExchange).with(RabbitMQNames.EMAIL_DEAD_LETTER_KEY);
    }

    @Bean
    Queue inventoryResultQueue() {
        return QueueBuilder.durable(RabbitMQNames.RESERVATION_RESULT_QUEUE)
                .deadLetterExchange(RabbitMQNames.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(RabbitMQNames.RESERVATION_RESULT_DEAD_LETTER_KEY)
                .build();
    }

    @Bean
    Queue inventoryReservationQueue() {
        return QueueBuilder.durable(RabbitMQNames.INVENTORY_RESERVATION_QUEUE)
                .deadLetterExchange(RabbitMQNames.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(RabbitMQNames.INVENTORY_RESERVATION_DEAD_LETTER_KEY)
                .build();
    }

    @Bean
    Queue inventoryReservationDeadLetterQueue() {
        return QueueBuilder.durable(RabbitMQNames.INVENTORY_RESERVATION_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding inventoryReservationDeadLetterBinding(Queue inventoryReservationDeadLetterQueue,
                                                 DirectExchange salesDeadLetterExchange) {
        return BindingBuilder.bind(inventoryReservationDeadLetterQueue)
                .to(salesDeadLetterExchange).with(RabbitMQNames.INVENTORY_RESERVATION_DEAD_LETTER_KEY);
    }

    @Bean
    Queue inventoryResultDeadLetterQueue() {
        return QueueBuilder.durable(RabbitMQNames.RESERVATION_RESULT_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding inventoryResultDeadLetterBinding(Queue inventoryResultDeadLetterQueue,
                                             DirectExchange salesDeadLetterExchange) {
        return BindingBuilder.bind(inventoryResultDeadLetterQueue)
                .to(salesDeadLetterExchange).with(RabbitMQNames.RESERVATION_RESULT_DEAD_LETTER_KEY);
    }

    @Bean
    Binding inventoryResultBinding(Queue inventoryResultQueue, DirectExchange salesEventsExchange) {
        return BindingBuilder.bind(inventoryResultQueue)
                .to(salesEventsExchange).with(RabbitMQNames.RESERVATION_RESULT_KEY);
    }

    @Bean
    Binding inventoryReservationBinding(Queue inventoryReservationQueue, DirectExchange salesEventsExchange) {
        return BindingBuilder.bind(inventoryReservationQueue)
                .to(salesEventsExchange).with(RabbitMQNames.RESERVATION_REQUEST_KEY);
    }

    @Bean
    MessageConverter rabbitJsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultJacksonJavaTypeMapper mapper = new DefaultJacksonJavaTypeMapper();
        mapper.setTrustedPackages("com.example.orderservice.dto", "com.example.productservice.dto");
        mapper.setTypePrecedence(JacksonJavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(mapper);
        return converter;
    }
}

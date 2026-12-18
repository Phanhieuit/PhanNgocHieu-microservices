package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQNames;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

@Component
public class EmailProducer {
    private final RabbitTemplate rabbitTemplate;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(String text) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);
        properties.setContentEncoding(StandardCharsets.UTF_8.name());
        rabbitTemplate.send("", RabbitMQNames.EMAIL_QUEUE,
                new Message(text.getBytes(StandardCharsets.UTF_8), properties));
        System.out.println("Producer - Đã gửi String message vào " + RabbitMQNames.EMAIL_QUEUE);
    }
}

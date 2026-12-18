package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQNames;
import com.example.orderservice.service.EmailService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true", matchIfMissing = true)
public class EmailConsumer {
    private final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQNames.EMAIL_QUEUE)
    public void receiveMessage(String message) {
        System.out.println("Consumer - Nhận String message: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        try {
            emailService.sendEmail(message);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AmqpRejectAndDontRequeueException("Consumer bị dừng khi mô phỏng gửi email", ex);
        }
    }
}

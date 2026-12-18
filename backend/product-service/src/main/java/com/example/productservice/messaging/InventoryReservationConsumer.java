package com.example.productservice.messaging;

import com.example.productservice.config.RabbitMQNames;
import com.example.productservice.dto.InventoryReservationRequested;
import com.example.productservice.dto.InventoryReservationResult;
import com.example.productservice.service.InventoryReservationService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true", matchIfMissing = true)
public class InventoryReservationConsumer {
    private final InventoryReservationService service;
    private final RabbitTemplate rabbitTemplate;
    private final Validator validator;

    public InventoryReservationConsumer(InventoryReservationService service,
                                        RabbitTemplate rabbitTemplate, Validator validator) {
        this.service = service;
        this.rabbitTemplate = rabbitTemplate;
        this.validator = validator;
    }

    @RabbitListener(queues = RabbitMQNames.INVENTORY_RESERVATION_QUEUE)
    public void receive(InventoryReservationRequested event) {
        if (event == null) throw new AmqpRejectAndDontRequeueException("Inventory message rỗng");
        Set<ConstraintViolation<InventoryReservationRequested>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String reason = violations.iterator().next().getMessage();
            throw new AmqpRejectAndDontRequeueException("Inventory message không hợp lệ: " + reason);
        }
        System.out.println("Inventory Consumer - Nhận đơn #" + event.orderId()
                + " trên thread " + Thread.currentThread().getName());
        InventoryReservationResult result = service.reserve(event);
        try {
            CorrelationData correlation = new CorrelationData(event.eventId() + ".result");
            rabbitTemplate.convertAndSend(RabbitMQNames.EXCHANGE, RabbitMQNames.RESERVATION_RESULT_KEY, result,
                    message -> {
                        message.getMessageProperties().setDeliveryMode(org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
                        message.getMessageProperties().setMessageId(event.eventId() + ".result");
                        return message;
                    }, correlation);
            var confirm = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirm.ack() || correlation.getReturned() != null) {
                throw new IllegalStateException("RabbitMQ chưa xác nhận kết quả xử lý tồn kho");
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Không gửi được kết quả giữ tồn kho về Order Service", ex);
        }
        System.out.println("Inventory Consumer - " + result.status() + ": " + result.message());
    }
}

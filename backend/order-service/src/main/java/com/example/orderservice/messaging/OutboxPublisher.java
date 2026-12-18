package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQNames;
import com.example.orderservice.entity.OutboxEvent;
import com.example.orderservice.dto.InventoryReservationRequested;
import com.example.orderservice.repository.OutboxEventRepository;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {
    private final OutboxEventRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxEventRepository repository, RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = repository.findTop25ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc("PENDING", LocalDateTime.now());
        for (OutboxEvent event : pending) publishOne(event);
    }

    private void publishOne(OutboxEvent event) {
        try {
            CorrelationData correlation = new CorrelationData(event.getEventId());
            Object payload = RabbitMQNames.RESERVATION_REQUEST_KEY.equals(event.getRoutingKey())
                    ? objectMapper.readValue(event.getPayload(), InventoryReservationRequested.class)
                    : objectMapper.readValue(event.getPayload(), Object.class);
            rabbitTemplate.convertAndSend(RabbitMQNames.EXCHANGE, event.getRoutingKey(), payload, message -> {
                message.getMessageProperties().setContentType("application/json");
                message.getMessageProperties().setDeliveryMode(org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setMessageId(event.getEventId());
                return message;
            }, correlation);
            var confirm = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirm.ack()) throw new IllegalStateException("RabbitMQ từ chối message: " + confirm.reason());
            if (correlation.getReturned() != null) throw new IllegalStateException("Không có queue nhận message cho routing key");
            markPublished(event.getEventId());
            System.out.println("Outbox - Đã publish event " + event.getEventId() + " lên " + event.getRoutingKey());
        } catch (Exception ex) {
            markFailed(event.getEventId(), ex);
            System.err.println("Outbox - Publish thất bại, sẽ thử lại: " + ex.getMessage());
        }
    }

    @Transactional
    public void markPublished(String eventId) {
        repository.findById(eventId).ifPresent(event -> {
            if ("PENDING".equals(event.getStatus())) { event.markPublished(); repository.save(event); }
        });
    }

    @Transactional
    public void markFailed(String eventId, Throwable failure) {
        repository.findById(eventId).ifPresent(event -> {
            if ("PENDING".equals(event.getStatus())) { event.markFailed(failure); repository.save(event); }
        });
    }
}

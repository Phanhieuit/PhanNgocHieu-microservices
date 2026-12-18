package com.example.orderservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "message_outbox", indexes = @Index(name = "idx_outbox_status_created", columnList = "status,created_at"))
public class OutboxEvent {
    @Id
    @Column(length = 36)
    private String eventId;

    @Column(name = "routing_key", nullable = false, length = 120)
    private String routingKey;

    @Lob
    @Column(nullable = false)
    private String payload;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(nullable = false)
    private int attempts;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "next_attempt_at", nullable = false)
    private LocalDateTime nextAttemptAt = LocalDateTime.now();

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    protected OutboxEvent() { }

    public OutboxEvent(String eventId, String routingKey, String payload) {
        this.eventId = eventId;
        this.routingKey = routingKey;
        this.payload = payload;
    }

    public String getEventId() { return eventId; }
    public String getRoutingKey() { return routingKey; }
    public String getPayload() { return payload; }
    public String getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public String getLastError() { return lastError; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getNextAttemptAt() { return nextAttemptAt; }
    public LocalDateTime getPublishedAt() { return publishedAt; }

    public void markPublished() {
        status = "PUBLISHED";
        publishedAt = LocalDateTime.now();
        lastError = null;
    }

    public void markFailed(Throwable failure) {
        attempts++;
        String reason = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
        lastError = reason.substring(0, Math.min(500, reason.length()));
        long delaySeconds = Math.min(60, 1L << Math.min(attempts - 1, 6));
        nextAttemptAt = LocalDateTime.now().plusSeconds(delaySeconds);
    }
}

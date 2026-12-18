package com.example.productservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_reservations", uniqueConstraints = @UniqueConstraint(name = "uk_inventory_reservation_order", columnNames = "order_id"))
public class InventoryReservation {
    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 500)
    private String message;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt = LocalDateTime.now();

    protected InventoryReservation() { }

    public InventoryReservation(String eventId, Long orderId, String status, String message) {
        this.eventId = eventId;
        this.orderId = orderId;
        this.status = status;
        this.message = message;
        this.processedAt = LocalDateTime.now();
    }

    public String getEventId() { return eventId; }
    public Long getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public LocalDateTime getProcessedAt() { return processedAt; }
}

package com.example.orderservice.dto;

import java.io.Serializable;
import java.time.Instant;

public record InventoryReservationResult(
        String eventId,
        Long orderId,
        String status,
        String message,
        Instant processedAt) implements Serializable { }

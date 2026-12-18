package com.example.orderservice.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InventoryReservationRequested(
        @NotBlank @Size(max = 36) String eventId,
        @NotNull @Positive Long orderId,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid InventoryReservationItem> items,
        Instant requestedAt) implements Serializable { }

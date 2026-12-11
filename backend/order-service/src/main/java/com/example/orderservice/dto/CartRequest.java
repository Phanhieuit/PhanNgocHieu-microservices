package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartRequest(
    @Positive Long customerId, @Size(max=150) String customerName, @Size(max=100) List<@NotNull @Valid OrderItemRequest> items
) {}

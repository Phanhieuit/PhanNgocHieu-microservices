package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderItemWriteRequest(
    @NotNull @Positive Long orderId, @NotNull @Positive Long productId, @NotNull @Min(1) @Max(10000) Integer quantity
) {}

package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(
    Long id, Long customerId, String customerName, LocalDateTime createdAt, BigDecimal totalAmount, List<CartItemResponse> items
) {}

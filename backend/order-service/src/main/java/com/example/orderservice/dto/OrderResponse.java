package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long id, String customerName, String customerPhone, String shippingAddress, String status,
    String inventoryStatus, String inventoryMessage, BigDecimal totalAmount, LocalDateTime createdAt,
    List<OrderItemResponse> items
) {}

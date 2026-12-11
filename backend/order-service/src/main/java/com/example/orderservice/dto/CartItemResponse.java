package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartItemResponse(
    Long id, Long cartId, Long productId, String productName, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal
) {}

package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderItemRequest(
    @NotNull @Positive Long productId, @NotNull @Min(value=1,message="Số lượng phải lớn hơn 0") @Max(10000) Integer quantity
) {}

package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderUpdateRequest(
    @NotBlank @Size(max=150) String customerName, @Size(max=20) String customerPhone, @Size(max=300) String shippingAddress,
    @NotBlank @Pattern(regexp="PENDING|CONFIRMED|SHIPPING|COMPLETED|CANCELLED") String status,
    @Size(min=1,max=100) List<@NotNull @Valid OrderItemRequest> items
) {}

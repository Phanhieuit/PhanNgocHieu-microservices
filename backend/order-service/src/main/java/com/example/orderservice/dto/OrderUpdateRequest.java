package com.example.orderservice.dto;

import jakarta.validation.constraints.*;

public record OrderUpdateRequest(
    @NotBlank @Size(max=150) String customerName, @Size(max=20) String customerPhone, @Size(max=300) String shippingAddress,
    @NotBlank @Pattern(regexp="PENDING|CONFIRMED|SHIPPING|COMPLETED|CANCELLED") String status
) {}

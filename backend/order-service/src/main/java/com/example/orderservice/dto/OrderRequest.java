package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderRequest(
    @NotBlank(message="Tên khách hàng không được trống") @Size(max=150) String customerName,
    @Size(max=20) String customerPhone, @Size(max=300) String shippingAddress,
    @NotEmpty(message="Đơn hàng phải có sản phẩm") @Size(max=100) List<@NotNull @Valid OrderItemRequest> items
) {}

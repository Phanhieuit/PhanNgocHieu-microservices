package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductRequest(
    @NotBlank(message="Tên sản phẩm không được trống") @Size(max=150) String name,
    @NotNull @Positive(message="Giá phải lớn hơn 0") @Digits(integer=13,fraction=2) BigDecimal price,
    @PositiveOrZero Integer quantity, @Size(max=1000) String description,
    @Positive Long categoryId, @Positive Long brandId,
    @Size(max=30) List<@NotNull @Valid ProductImageInput> images
) {}

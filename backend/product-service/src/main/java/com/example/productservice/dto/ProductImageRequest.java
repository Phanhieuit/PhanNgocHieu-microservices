package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductImageRequest(
    @NotNull @Positive Long productId, @NotBlank @Size(max=500) String imageUrl, Boolean isPrimary
) {}

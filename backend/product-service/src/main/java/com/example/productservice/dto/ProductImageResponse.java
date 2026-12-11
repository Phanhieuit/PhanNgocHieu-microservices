package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductImageResponse(
    Long id, Long productId, String imageUrl, Boolean isPrimary
) {}

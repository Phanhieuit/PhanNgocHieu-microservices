package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
    Long id, String name, BigDecimal price, Integer quantity, String description, LookupResponse category, LookupResponse brand, List<ProductImageResponse> images
) {}

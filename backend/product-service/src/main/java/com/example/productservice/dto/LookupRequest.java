package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LookupRequest(
    @NotBlank(message="Tên không được trống") @Size(max=100) String name, @Size(max=500) String description
) {}

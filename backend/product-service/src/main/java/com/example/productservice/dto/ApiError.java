package com.example.productservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
    String timestamp, int status, String message, String path, java.util.Map<String,String> errors
) {}

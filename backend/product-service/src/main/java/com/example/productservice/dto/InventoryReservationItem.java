package com.example.productservice.dto;

import java.io.Serializable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InventoryReservationItem(@NotNull @Positive Long productId,
        @NotNull @Min(1) @Max(10000) Integer quantity) implements Serializable { }

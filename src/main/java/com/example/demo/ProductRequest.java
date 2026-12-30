package com.example.demo;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductRequest(

        @NotBlank(message = "SKU cannot be blank")
        String sku,

        @NotBlank(message = "Product name cannot be blank")
        String name,

        @NotBlank(message = "Category cannot be blank")
        String category,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @Min(value = 0, message = "Stock cannot be negative")
        int stock,

        @NotNull(message = "Supplier ID is required")
        Long supplierId
) {
}
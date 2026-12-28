package com.ecommerce.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class ProductDtos {
    private ProductDtos() {}

    public record CategoryRequest(@NotBlank String name, String description) {}

    public record CategoryResponse(Long id, String name, String description) {}

    public record ProductRequest(
            @NotBlank String name,
            String description,
            @NotNull @DecimalMin(value = "0.01", message = "must be greater than 0") BigDecimal price,
            @NotNull @Min(0) Integer stock,
            String imageUrl,
            @NotNull Long categoryId) {}

    public record ProductResponse(Long id, String name, String description, BigDecimal price,
                                  Integer stock, String imageUrl, Long categoryId, String categoryName) {}
}

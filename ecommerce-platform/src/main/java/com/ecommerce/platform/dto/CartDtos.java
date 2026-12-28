package com.ecommerce.platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class CartDtos {
    private CartDtos() {}

    public record AddToCartRequest(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {}

    public record UpdateCartItemRequest(@NotNull @Min(1) Integer quantity) {}

    public record CartItemResponse(Long itemId, Long productId, String productName,
                                   BigDecimal unitPrice, Integer quantity, BigDecimal subtotal) {}

    public record CartResponse(List<CartItemResponse> items, BigDecimal total) {}
}

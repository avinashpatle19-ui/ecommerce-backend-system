package com.ecommerce.platform.dto;

import com.ecommerce.platform.entity.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class OrderDtos {
    private OrderDtos() {}

    public record CheckoutRequest(@NotBlank String shippingAddress) {}

    public record UpdateStatusRequest(@NotNull OrderStatus status) {}

    public record OrderItemResponse(Long productId, String productName, BigDecimal unitPrice,
                                    Integer quantity, BigDecimal subtotal) {}

    public record OrderResponse(Long id, OrderStatus status, BigDecimal totalAmount,
                                String shippingAddress, LocalDateTime createdAt,
                                List<OrderItemResponse> items) {}
}

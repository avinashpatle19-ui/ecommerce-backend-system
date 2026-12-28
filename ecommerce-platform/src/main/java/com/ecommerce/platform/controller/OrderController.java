package com.ecommerce.platform.controller;

import com.ecommerce.platform.dto.OrderDtos.CheckoutRequest;
import com.ecommerce.platform.dto.OrderDtos.OrderResponse;
import com.ecommerce.platform.service.OrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Checkout: converts the current cart into an order. */
    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal UserDetails user,
                                                  @Valid @RequestBody CheckoutRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(user.getUsername(), req));
    }

    @GetMapping
    public Page<OrderResponse> myOrders(@AuthenticationPrincipal UserDetails user,
                                        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
                                        Pageable pageable) {
        return orderService.myOrders(user.getUsername(), pageable);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        return orderService.myOrder(user.getUsername(), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        return orderService.cancelMyOrder(user.getUsername(), id);
    }
}

package com.ecommerce.platform.controller;

import com.ecommerce.platform.dto.CartDtos.AddToCartRequest;
import com.ecommerce.platform.dto.CartDtos.CartResponse;
import com.ecommerce.platform.dto.CartDtos.UpdateCartItemRequest;
import com.ecommerce.platform.service.CartService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get(@AuthenticationPrincipal UserDetails user) {
        return cartService.getCart(user.getUsername());
    }

    @PostMapping("/items")
    public CartResponse add(@AuthenticationPrincipal UserDetails user,
                            @Valid @RequestBody AddToCartRequest req) {
        return cartService.addItem(user.getUsername(), req);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse update(@AuthenticationPrincipal UserDetails user, @PathVariable Long itemId,
                               @Valid @RequestBody UpdateCartItemRequest req) {
        return cartService.updateItem(user.getUsername(), itemId, req);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(@AuthenticationPrincipal UserDetails user, @PathVariable Long itemId) {
        return cartService.removeItem(user.getUsername(), itemId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@AuthenticationPrincipal UserDetails user) {
        cartService.clear(user.getUsername());
        return ResponseEntity.noContent().build();
    }
}

package com.ecommerce.platform.service;

import com.ecommerce.platform.dto.OrderDtos.CheckoutRequest;
import com.ecommerce.platform.dto.OrderDtos.OrderItemResponse;
import com.ecommerce.platform.dto.OrderDtos.OrderResponse;
import com.ecommerce.platform.entity.*;
import com.ecommerce.platform.exception.BadRequestException;
import com.ecommerce.platform.exception.ResourceNotFoundException;
import com.ecommerce.platform.repository.CartRepository;
import com.ecommerce.platform.repository.OrderRepository;
import com.ecommerce.platform.repository.ProductRepository;
import com.ecommerce.platform.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.ecommerce.platform.entity.OrderStatus.*;

@Service
public class OrderService {

    /** Allowed order lifecycle transitions. */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            PLACED, Set.of(CONFIRMED, CANCELLED),
            CONFIRMED, Set.of(SHIPPED, CANCELLED),
            SHIPPED, Set.of(DELIVERED),
            DELIVERED, Set.of(),
            CANCELLED, Set.of());

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, CartRepository cartRepository,
                        ProductRepository productRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    /** Turns the user's cart into an order, deducting stock atomically. */
    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest req) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        Order order = new Order(user, req.shippingAddress().trim());
        BigDecimal total = BigDecimal.ZERO;

        // Lock products in a fixed (id) order to avoid deadlocks between concurrent checkouts.
        List<CartItem> sorted = cart.getItems().stream()
                .sorted(Comparator.comparing((CartItem i) -> i.getProduct().getId()))
                .toList();

        for (CartItem cartItem : sorted) {
            Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product no longer exists"));
            if (!product.isActive() || product.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for '" + product.getName() + "'");
            }
            product.setStock(product.getStock() - cartItem.getQuantity());
            order.addItem(new OrderItem(product, product.getName(), product.getPrice(), cartItem.getQuantity()));
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);
        cart.getItems().clear();
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> myOrders(String email, Pageable pageable) {
        User user = getUser(email);
        return orderRepository.findByUserId(user.getId(), pageable).map(OrderService::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse myOrder(String email, Long orderId) {
        return toResponse(findOwnedOrder(email, orderId));
    }

    @Transactional
    public OrderResponse cancelMyOrder(String email, Long orderId) {
        Order order = findOwnedOrder(email, orderId);
        changeStatus(order, CANCELLED);
        return toResponse(order);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public Page<OrderResponse> allOrders(OrderStatus status, Pageable pageable) {
        Page<Order> page = (status == null)
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
        return page.map(OrderService::toResponse);
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        changeStatus(order, newStatus);
        return toResponse(order);
    }

    // ---------- helpers ----------

    private void changeStatus(Order order, OrderStatus next) {
        if (!ALLOWED.get(order.getStatus()).contains(next)) {
            throw new BadRequestException("Cannot change order status from " + order.getStatus() + " to " + next);
        }
        if (next == CANCELLED) {
            for (OrderItem item : order.getItems()) {
                productRepository.findByIdForUpdate(item.getProduct().getId())
                        .ifPresent(p -> p.setStock(p.getStock() + item.getQuantity()));
            }
        }
        order.setStatus(next);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Order findOwnedOrder(String email, Long orderId) {
        User user = getUser(email);
        return orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private static OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProduct().getId(), i.getProductName(), i.getUnitPrice(),
                        i.getQuantity(), i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new OrderResponse(o.getId(), o.getStatus(), o.getTotalAmount(), o.getShippingAddress(),
                o.getCreatedAt(), items);
    }
}

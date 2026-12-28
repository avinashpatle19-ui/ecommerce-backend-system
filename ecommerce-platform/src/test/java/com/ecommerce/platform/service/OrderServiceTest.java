package com.ecommerce.platform.service;

import com.ecommerce.platform.dto.OrderDtos.CheckoutRequest;
import com.ecommerce.platform.dto.OrderDtos.OrderResponse;
import com.ecommerce.platform.entity.*;
import com.ecommerce.platform.exception.BadRequestException;
import com.ecommerce.platform.repository.CartRepository;
import com.ecommerce.platform.repository.OrderRepository;
import com.ecommerce.platform.repository.ProductRepository;
import com.ecommerce.platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock UserRepository userRepository;
    @Mock CartRepository cartRepository;
    @Mock ProductRepository productRepository;
    @Mock OrderRepository orderRepository;

    OrderService orderService;
    User user;
    Product product;
    Cart cart;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userRepository, cartRepository, productRepository, orderRepository);

        user = new User("Test", "test@shop.com", "hash", Role.USER);
        user.setId(1L);

        Category category = new Category("Books", "desc");
        category.setId(1L);

        product = new Product("Book", "desc", new BigDecimal("100.00"), 10, category);
        product.setId(5L);

        cart = new Cart(user);
        cart.setId(1L);

        when(userRepository.findByEmail("test@shop.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void checkoutCreatesOrderAndReducesStock() {
        cart.getItems().add(new CartItem(cart, product, 3));

        OrderResponse response = orderService.checkout("test@shop.com", new CheckoutRequest("Pune"));

        assertEquals(OrderStatus.PLACED, response.status());
        assertEquals(0, new BigDecimal("300.00").compareTo(response.totalAmount()));
        assertEquals(1, response.items().size());
        assertEquals(7, product.getStock());
        assertTrue(cart.getItems().isEmpty(), "cart should be emptied after checkout");
    }

    @Test
    void checkoutFailsWhenStockIsInsufficient() {
        cart.getItems().add(new CartItem(cart, product, 11));

        assertThrows(BadRequestException.class,
                () -> orderService.checkout("test@shop.com", new CheckoutRequest("Pune")));
        assertEquals(10, product.getStock());
    }

    @Test
    void checkoutFailsForEmptyCart() {
        assertThrows(BadRequestException.class,
                () -> orderService.checkout("test@shop.com", new CheckoutRequest("Pune")));
    }

    @Test
    void cancelRestoresStock() {
        cart.getItems().add(new CartItem(cart, product, 4));
        OrderResponse placed = orderService.checkout("test@shop.com", new CheckoutRequest("Pune"));
        assertEquals(6, product.getStock());

        Order order = new Order(user, "Pune");
        order.setId(99L);
        order.addItem(new OrderItem(product, "Book", product.getPrice(), 4));
        when(orderRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.of(order));

        OrderResponse cancelled = orderService.cancelMyOrder("test@shop.com", 99L);

        assertEquals(OrderStatus.CANCELLED, cancelled.status());
        assertEquals(10, product.getStock());
        assertNotNull(placed);
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        Order order = new Order(user, "Pune");
        order.setId(100L);
        order.setStatus(OrderStatus.SHIPPED);
        when(orderRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class, () -> orderService.cancelMyOrder("test@shop.com", 100L));
    }
}

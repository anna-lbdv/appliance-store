package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.OrderDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.*;
import com.epam.appliancestore.exception.EmptyCartException;
import com.epam.appliancestore.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;
    @Mock private VoucherRepository voucherRepository;
    @Mock private GenericMapper mapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User user;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setCartItems(new HashSet<>());
    }

    @Test
    void createOrderFromCart_EmptyCart_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(1L)).thenReturn(Optional.of(cart));

        assertThrows(EmptyCartException.class, () -> orderService.createOrderFromCart(1L, null));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrderFromCart_Success() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Test");

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(100.0));
        product.setStockQuantity(10);
        product.setCategory(category);

        CartItem cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cart.getCartItems().add(cartItem);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(1L)).thenReturn(Optional.of(cart));

        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setUser(user);
        savedOrder.setOrderDate(LocalDateTime.now());
        savedOrder.setStatus(OrderStatus.PENDING);
        savedOrder.setTotalAmount(BigDecimal.valueOf(200.0));
        savedOrder.setOrderItems(new HashSet<>());
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        OrderDto result = orderService.createOrderFromCart(1L, null);

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(200.0), result.getTotalAmount());
        assertTrue(cart.getCartItems().isEmpty());
        verify(orderRepository).save(any(Order.class));
    }
}

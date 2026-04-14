package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.OrderDto;
import com.epam.appliancestore.dto.OrderItemDto;
import com.epam.appliancestore.dto.OrderStatusUpdateDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.Cart;
import com.epam.appliancestore.entity.CartItem;
import com.epam.appliancestore.entity.DiscountType;
import com.epam.appliancestore.entity.Order;
import com.epam.appliancestore.entity.OrderItem;
import com.epam.appliancestore.entity.OrderStatus;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.entity.User;
import com.epam.appliancestore.entity.Voucher;
import com.epam.appliancestore.exception.EmptyCartException;
import com.epam.appliancestore.exception.InsufficientStockException;
import com.epam.appliancestore.exception.InvalidVoucherException;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.repository.CartRepository;
import com.epam.appliancestore.repository.OrderRepository;
import com.epam.appliancestore.repository.ProductRepository;
import com.epam.appliancestore.repository.UserRepository;
import com.epam.appliancestore.repository.VoucherRepository;
import com.epam.appliancestore.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final VoucherRepository voucherRepository;
    private final GenericMapper mapper;

    @Override
    @Transactional
    public OrderDto createOrderFromCart(Long userId, String voucherCode) {
        log.info("Starting order creation for user {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        Set<CartItem> cartItems = cart.getCartItems();
        if (cartItems.isEmpty()) {
            log.warn("Order creation failed - Cart is empty for user {}", userId);
            throw new EmptyCartException("Cannot create order from an empty cart");
        }

        Voucher voucher = null;
        if (voucherCode != null && !voucherCode.trim().isEmpty()) {
            voucher = voucherRepository.findByCode(voucherCode)
                    .orElseThrow(() -> new InvalidVoucherException("Voucher not found"));
            
            if (!voucher.getActive() || (voucher.getExpirationDate() != null && voucher.getExpirationDate().isBefore(LocalDate.now()))) {
                throw new InvalidVoucherException("Voucher is expired or inactive");
            }
        }

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
            
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(itemTotal);
        }

        BigDecimal totalAmount = subtotal;
        if (voucher != null) {
            if (voucher.getDiscountType() == DiscountType.PERCENTAGE) {
                BigDecimal discount = subtotal.multiply(voucher.getDiscountValue()).divide(BigDecimal.valueOf(100));
                totalAmount = subtotal.subtract(discount);
            } else if (voucher.getDiscountType() == DiscountType.FIXED_AMOUNT) {
                totalAmount = subtotal.subtract(voucher.getDiscountValue());
            }
            if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                totalAmount = BigDecimal.ZERO;
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);
        order.setVoucher(voucher);

        Set<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProduct().getPrice());
            return orderItem;
        }).collect(Collectors.toSet());

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        cart.getCartItems().clear();
        cartRepository.save(cart);

        log.info("Successfully created order {} for user {}", savedOrder.getId(), userId);
        return mapToOrderDto(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .map(this::mapToOrderDto)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUser_Id(userId).stream()
                .map(this::mapToOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatusUpdateDto updateDto) {
        log.info("Updating order status for order ID: {} to {}", orderId, updateDto.getStatus());
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        try {
            OrderStatus newStatus = OrderStatus.valueOf(updateDto.getStatus().toUpperCase());
            order.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid order status: " + updateDto.getStatus());
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToOrderDto(updatedOrder);
    }

    private OrderDto mapToOrderDto(Order order) {
        List<OrderItemDto> items = order.getOrderItems().stream()
                .map(item -> OrderItemDto.builder()
                        .id(item.getId())
                        .product(mapper.toProductDto(item.getProduct()))
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .voucher(mapper.toVoucherDto(order.getVoucher()))
                .items(items)
                .build();
    }
}

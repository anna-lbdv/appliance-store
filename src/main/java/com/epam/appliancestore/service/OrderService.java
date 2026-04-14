package com.epam.appliancestore.service;

import com.epam.appliancestore.dto.OrderDto;
import com.epam.appliancestore.dto.OrderStatusUpdateDto;

import java.util.List;

public interface OrderService {
    OrderDto createOrderFromCart(Long userId, String voucherCode);
    OrderDto getOrderById(Long orderId);
    List<OrderDto> getOrdersByUser(Long userId);
    List<OrderDto> getAllOrders();
    OrderDto updateOrderStatus(Long orderId, OrderStatusUpdateDto updateDto);
}

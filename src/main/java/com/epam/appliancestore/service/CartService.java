package com.epam.appliancestore.service;

import com.epam.appliancestore.dto.AddToCartDto;
import com.epam.appliancestore.dto.CartDto;

public interface CartService {
    CartDto getCartForUser(Long userId);
    CartDto addToCart(Long userId, AddToCartDto addToCartDto);
    CartDto updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity);
    CartDto removeFromCart(Long userId, Long cartItemId);
    CartDto clearCart(Long userId);
}

package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.AddToCartDto;
import com.epam.appliancestore.dto.CartDto;
import com.epam.appliancestore.dto.CartItemDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.Cart;
import com.epam.appliancestore.entity.CartItem;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.entity.User;
import com.epam.appliancestore.exception.InsufficientStockException;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.repository.CartItemRepository;
import com.epam.appliancestore.repository.CartRepository;
import com.epam.appliancestore.repository.ProductRepository;
import com.epam.appliancestore.repository.UserRepository;
import com.epam.appliancestore.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final GenericMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public CartDto getCartForUser(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto addToCart(Long userId, AddToCartDto addToCartDto) {
        log.info("Adding product {} to cart for user {}", addToCartDto.getProductId(), userId);
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(addToCartDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getStockQuantity() < addToCartDto.getQuantity()) {
            log.warn("Insufficient stock for product {} requested by user {}", product.getId(), userId);
            throw new InsufficientStockException("Requested quantity exceeds available stock");
        }

        Optional<CartItem> existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + addToCartDto.getQuantity();
            if (product.getStockQuantity() < newQuantity) {
                 throw new InsufficientStockException("Total requested quantity exceeds available stock");
            }
            item.setQuantity(newQuantity);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(addToCartDto.getQuantity());
            cart.getCartItems().add(cartItem);
        }

        cartRepository.save(cart);
        return mapToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
             throw new ResourceNotFoundException("Cart item does not belong to your cart");
        }

        if (cartItem.getProduct().getStockQuantity() < quantity) {
            throw new InsufficientStockException("Requested quantity exceeds available stock");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        
        return mapToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto removeFromCart(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item does not belong to your cart");
        }

        cart.getCartItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
        return mapToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto clearCart(Long userId) {
        log.info("Clearing cart for user {}", userId);
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteAll(cart.getCartItems());
        cart.getCartItems().clear();
        return mapToCartDto(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUser_Id(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    private CartDto mapToCartDto(Cart cart) {
        List<CartItemDto> items = cart.getCartItems().stream()
                .map(item -> {
                    BigDecimal subtotal = item.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    return CartItemDto.builder()
                            .id(item.getId())
                            .product(mapper.toProductDto(item.getProduct()))
                            .quantity(item.getQuantity())
                            .subtotal(subtotal)
                            .build();
                })
                .collect(Collectors.toList());

        BigDecimal totalAmount = items.stream()
                .map(CartItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(items)
                .totalAmount(totalAmount)
                .build();
    }
}

package com.epam.appliancestore.controller;

import com.epam.appliancestore.dto.AddToCartDto;
import com.epam.appliancestore.security.CustomUserDetails;
import com.epam.appliancestore.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public String viewCart(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("cart", cartService.getCartForUser(userDetails.getId()));
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@AuthenticationPrincipal CustomUserDetails userDetails,
                            @ModelAttribute @Valid AddToCartDto dto,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Invalid quantity");
            return "redirect:/catalog/product/" + dto.getProductId();
        }
        try {
            cartService.addToCart(userDetails.getId(), dto);
            redirectAttributes.addFlashAttribute("success", "Item added to cart");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update/{itemId}")
    public String updateQuantity(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @PathVariable Long itemId,
                                 @RequestParam Integer quantity,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.updateCartItemQuantity(userDetails.getId(), itemId, quantity);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{itemId}")
    public String removeItem(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long itemId) {
        cartService.removeFromCart(userDetails.getId(), itemId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(@AuthenticationPrincipal CustomUserDetails userDetails) {
        cartService.clearCart(userDetails.getId());
        return "redirect:/cart";
    }
}

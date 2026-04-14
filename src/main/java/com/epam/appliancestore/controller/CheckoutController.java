package com.epam.appliancestore.controller;

import com.epam.appliancestore.security.CustomUserDetails;
import com.epam.appliancestore.service.CartService;
import com.epam.appliancestore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;

    @GetMapping
    public String checkoutPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("cart", cartService.getCartForUser(userDetails.getId()));
        return "checkout";
    }

    @PostMapping("/order")
    public String placeOrder(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @RequestParam(required = false) String voucherCode,
                             RedirectAttributes redirectAttributes) {
        try {
            orderService.createOrderFromCart(userDetails.getId(), voucherCode);
            redirectAttributes.addFlashAttribute("success", "Order placed successfully!");
            return "redirect:/orders/my";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/checkout";
        }
    }
}

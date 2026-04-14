package com.epam.appliancestore.controller;

import com.epam.appliancestore.dto.OrderStatusUpdateDto;
import com.epam.appliancestore.security.CustomUserDetails;
import com.epam.appliancestore.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/orders/my")
    public String myOrders(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("orders", orderService.getOrdersByUser(userDetails.getId()));
        return "my-orders";
    }

    @GetMapping("/orders/manage")
    public String manageOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "manage-orders";
    }

    @GetMapping("/orders/manage/details/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public String orderDetails(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrderById(id));
        return "order-details";
    }

    @PostMapping("/orders/manage/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, 
                                    @ModelAttribute @Valid OrderStatusUpdateDto dto, 
                                    BindingResult result,
                                    Model model) {
        if (!result.hasErrors()) {
            orderService.updateOrderStatus(id, dto);
        }
        return "redirect:/orders/manage";
    }
}

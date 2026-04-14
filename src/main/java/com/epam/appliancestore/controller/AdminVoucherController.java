package com.epam.appliancestore.controller;

import com.epam.appliancestore.entity.DiscountType;
import com.epam.appliancestore.entity.Voucher;
import com.epam.appliancestore.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vouchers/manage")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminVoucherController {

    private final VoucherRepository voucherRepository;

    @GetMapping
    public String manageVouchers(Model model) {
        model.addAttribute("vouchers", voucherRepository.findAll());
        return "manage-vouchers";
    }

    @GetMapping("/create")
    public String createVoucherForm(Model model) {
        Voucher voucher = new Voucher();
        voucher.setActive(true);
        model.addAttribute("voucher", voucher);
        model.addAttribute("discountTypes", DiscountType.values());
        return "create-voucher";
    }

    @PostMapping("/create")
    public String createVoucher(@ModelAttribute("voucher") Voucher voucher, RedirectAttributes redirectAttributes) {
        if (voucher.getActive() == null) voucher.setActive(true);
        if (voucherRepository.findByCode(voucher.getCode()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Voucher code already exists");
            return "redirect:/vouchers/manage/create";
        }
        voucherRepository.save(voucher);
        return "redirect:/vouchers/manage";
    }

    @PostMapping("/toggle/{id}")
    public String toggleVoucher(@PathVariable Long id) {
        voucherRepository.findById(id).ifPresent(voucher -> {
            voucher.setActive(!voucher.getActive());
            voucherRepository.save(voucher);
        });
        return "redirect:/vouchers/manage";
    }
}

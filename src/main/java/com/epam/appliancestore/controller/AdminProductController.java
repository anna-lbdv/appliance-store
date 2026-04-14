package com.epam.appliancestore.controller;

import com.epam.appliancestore.dto.ProductCreateUpdateDto;
import com.epam.appliancestore.dto.ProductDto;
import com.epam.appliancestore.repository.CategoryRepository;
import com.epam.appliancestore.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products/manage")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String manageProducts(Model model) {
        model.addAttribute("products", productService.findAllList());
        return "manage-products";
    }

    @GetMapping("/create")
    public String createProductForm(Model model) {
        model.addAttribute("productDto", new ProductCreateUpdateDto());
        model.addAttribute("categories", categoryRepository.findAll());
        return "create-product";
    }

    @PostMapping("/create")
    public String createProduct(@ModelAttribute("productDto") @Valid ProductCreateUpdateDto dto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "create-product";
        }
        productService.createProduct(dto);
        return "redirect:/products/manage";
    }

    @GetMapping("/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        ProductDto existing = productService.findById(id);
        ProductCreateUpdateDto dto = new ProductCreateUpdateDto();
        dto.setName(existing.getName());
        dto.setDescription(existing.getDescription());
        dto.setPrice(existing.getPrice());
        dto.setStockQuantity(existing.getStockQuantity());
        dto.setCategoryId(existing.getCategory() != null ? existing.getCategory().getId() : null);
        model.addAttribute("productDto", dto);
        model.addAttribute("productId", id);
        model.addAttribute("categories", categoryRepository.findAll());
        return "edit-product";
    }

    @PostMapping("/edit/{id}")
    public String updateProduct(@PathVariable Long id, @ModelAttribute("productDto") @Valid ProductCreateUpdateDto dto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("categories", categoryRepository.findAll());
            return "edit-product";
        }
        productService.updateProduct(id, dto);
        return "redirect:/products/manage";
    }
}

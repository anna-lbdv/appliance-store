package com.epam.appliancestore.controller;

import com.epam.appliancestore.repository.FavoriteRepository;
import com.epam.appliancestore.security.CustomUserDetails;
import com.epam.appliancestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.epam.appliancestore.dto.ProductDto;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final ProductService productService;
    private final FavoriteRepository favoriteRepository;
    private final MessageSource messageSource;

    @GetMapping("/catalog")
    public String catalog(Model model, 
                          @RequestParam(required = false) String search, 
                          @RequestParam(required = false) Long category,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "12") int size,
                          @RequestParam(defaultValue = "name,asc") String sort) {
                          
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        if (search != null && !search.isEmpty()) model.addAttribute("search", search);
        if (category != null) model.addAttribute("category", category);

        Page<ProductDto> productPage;
        if ("name".equals(sortParams[0])) {
            Pageable unpaged = PageRequest.of(0, Integer.MAX_VALUE);
            List<ProductDto> all;
            if (search != null && !search.isEmpty()) {
                all = productService.searchByName(search, unpaged).getContent();
            } else if (category != null) {
                all = productService.findByCategory(category, unpaged).getContent();
            } else {
                all = productService.findAll(unpaged).getContent();
            }
            Locale locale = LocaleContextHolder.getLocale();
            Collator collator = Collator.getInstance(locale);
            collator.setStrength(Collator.PRIMARY);
            Comparator<ProductDto> byLocalizedName = Comparator.comparing(p -> localizedName(p, locale), collator);
            if (direction == Sort.Direction.DESC) byLocalizedName = byLocalizedName.reversed();
            List<ProductDto> sorted = all.stream().sorted(byLocalizedName).collect(Collectors.toList());
            int from = Math.min(page * size, sorted.size());
            int to = Math.min(from + size, sorted.size());
            productPage = new PageImpl<>(sorted.subList(from, to), PageRequest.of(page, size), sorted.size());
        } else {
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
            if (search != null && !search.isEmpty()) {
                productPage = productService.searchByName(search, pageable);
            } else if (category != null) {
                productPage = productService.findByCategory(category, pageable);
            } else {
                productPage = productService.findAll(pageable);
            }
        }
        
        model.addAttribute("productPage", productPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("sort", sort);
        
        return "catalog";
    }

    private String localizedName(ProductDto p, Locale locale) {
        try {
            return messageSource.getMessage("product." + p.getId() + ".name", null, locale);
        } catch (org.springframework.context.NoSuchMessageException e) {
            return p.getName();
        }
    }

    @GetMapping("/catalog/product/{id}")
    public String productDetails(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("product", productService.findById(id));
        Long favoriteId = userDetails == null ? null
                : favoriteRepository.findByUser_IdAndProduct_Id(userDetails.getId(), id).map(f -> f.getId()).orElse(null);
        model.addAttribute("favoriteId", favoriteId);
        model.addAttribute("isFavorite", favoriteId != null);
        return "product-details";
    }

    @GetMapping("/products/view/{id}")
    public String productView(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("product", productService.findById(id));
        Long favoriteId = userDetails == null ? null
                : favoriteRepository.findByUser_IdAndProduct_Id(userDetails.getId(), id).map(f -> f.getId()).orElse(null);
        model.addAttribute("favoriteId", favoriteId);
        model.addAttribute("isFavorite", favoriteId != null);
        return "product-details";
    }
}

package com.epam.appliancestore.controller;

import com.epam.appliancestore.entity.Favorite;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.entity.User;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.repository.FavoriteRepository;
import com.epam.appliancestore.repository.ProductRepository;
import com.epam.appliancestore.repository.UserRepository;
import com.epam.appliancestore.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final MessageSource messageSource;

    @GetMapping
    public String myFavorites(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<Favorite> favorites = favoriteRepository.findByUser_Id(userDetails.getId());
        model.addAttribute("favorites", favorites);
        return "favorites";
    }

    @PostMapping("/add/{productId}")
    public String addFavorite(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long productId, RedirectAttributes redirectAttributes) {
        Optional<Favorite> existing = favoriteRepository.findByUser_IdAndProduct_Id(userDetails.getId(), productId);
        String msgKey;
        if (existing.isEmpty()) {
            User user = userRepository.findById(userDetails.getId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setProduct(product);
            favoriteRepository.save(favorite);
            msgKey = "msg.favorites.added";
        } else {
            msgKey = "msg.favorites.already";
        }
        redirectAttributes.addFlashAttribute("success", messageSource.getMessage(msgKey, null, LocaleContextHolder.getLocale()));
        return "redirect:/catalog/product/" + productId;
    }

    @PostMapping("/remove/{id}")
    public String removeFavorite(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @PathVariable Long id,
                                 @org.springframework.web.bind.annotation.RequestParam(required = false) Long productId,
                                 RedirectAttributes redirectAttributes) {
        favoriteRepository.findById(id).ifPresent(favorite -> {
            if (favorite.getUser().getId().equals(userDetails.getId())) {
                favoriteRepository.delete(favorite);
            }
        });
        if (productId != null) {
            redirectAttributes.addFlashAttribute("success", messageSource.getMessage("msg.favorites.removed", null, LocaleContextHolder.getLocale()));
            return "redirect:/catalog/product/" + productId;
        }
        return "redirect:/favorites";
    }
}

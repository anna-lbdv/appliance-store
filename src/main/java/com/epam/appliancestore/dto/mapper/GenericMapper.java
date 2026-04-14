package com.epam.appliancestore.dto.mapper;

import com.epam.appliancestore.dto.CategoryDto;
import com.epam.appliancestore.dto.ProductDto;
import com.epam.appliancestore.dto.UserDto;
import com.epam.appliancestore.dto.VoucherDto;
import com.epam.appliancestore.entity.Category;
import com.epam.appliancestore.entity.Product;
import com.epam.appliancestore.entity.User;
import com.epam.appliancestore.entity.Voucher;
import org.springframework.stereotype.Component;

@Component
public class GenericMapper {

    public UserDto toUserDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole() != null ? user.getRole().getName().name() : null)
                .build();
    }

    public CategoryDto toCategoryDto(Category category) {
        if (category == null) return null;
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }

    public ProductDto toProductDto(Product product) {
        if (product == null) return null;
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .category(toCategoryDto(product.getCategory()))
                .build();
    }

    public VoucherDto toVoucherDto(Voucher voucher) {
        if (voucher == null) return null;
        return VoucherDto.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .discountType(voucher.getDiscountType().name())
                .discountValue(voucher.getDiscountValue())
                .expirationDate(voucher.getExpirationDate())
                .active(voucher.getActive())
                .build();
    }
}

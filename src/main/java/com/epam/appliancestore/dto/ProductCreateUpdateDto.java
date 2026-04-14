package com.epam.appliancestore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCreateUpdateDto {

    @NotBlank(message = "{validation.product.name.empty}")
    private String name;

    private String description;

    @NotNull(message = "{validation.product.price.required}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{validation.product.price.min}")
    private BigDecimal price;

    @NotNull(message = "{validation.product.stock.required}")
    @Min(value = 0, message = "{validation.product.stock.min}")
    private Integer stockQuantity;

    @NotNull(message = "{validation.product.category.required}")
    private Long categoryId;
}

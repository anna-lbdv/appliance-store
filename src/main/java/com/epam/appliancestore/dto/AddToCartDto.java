package com.epam.appliancestore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddToCartDto {
    
    @NotNull(message = "{validation.productId.required}")
    private Long productId;

    @NotNull(message = "{validation.quantity.required}")
    @Min(value = 1, message = "{validation.quantity.min}")
    private Integer quantity;
}

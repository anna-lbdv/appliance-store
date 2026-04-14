package com.epam.appliancestore.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class VoucherDto {
    private Long id;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private LocalDate expirationDate;
    private Boolean active;
}

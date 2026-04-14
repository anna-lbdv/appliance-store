package com.epam.appliancestore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderStatusUpdateDto {
    @NotBlank(message = "{validation.status.empty}")
    private String status;
}

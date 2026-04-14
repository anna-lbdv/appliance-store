package com.epam.appliancestore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {
    @NotBlank(message = "{validation.username.empty}")
    private String username;

    @NotBlank(message = "{validation.password.empty}")
    private String password;
}

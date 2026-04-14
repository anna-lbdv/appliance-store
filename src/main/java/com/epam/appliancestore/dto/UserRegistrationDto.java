package com.epam.appliancestore.dto;

import com.epam.appliancestore.validation.PasswordMatches;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@PasswordMatches
public class UserRegistrationDto {

    @NotBlank(message = "{validation.username.empty}")
    @Size(min = 3, max = 50, message = "{validation.username.size}")
    private String username;

    @NotBlank(message = "{validation.email.empty}")
    @Email(message = "{validation.email.valid}")
    private String email;

    @NotBlank(message = "{validation.password.empty}")
    @Size(min = 6, message = "{validation.password.size}")
    private String password;

    @NotBlank(message = "{validation.matchingPassword.empty}")
    private String matchingPassword;
}

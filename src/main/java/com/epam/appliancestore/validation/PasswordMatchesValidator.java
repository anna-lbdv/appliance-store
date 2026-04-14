package com.epam.appliancestore.validation;

import com.epam.appliancestore.dto.UserRegistrationDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {

    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        if (obj instanceof UserRegistrationDto dto) {
            return dto.getPassword() != null && dto.getPassword().equals(dto.getMatchingPassword());
        }
        return true;
    }
}

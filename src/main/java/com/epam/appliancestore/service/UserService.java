package com.epam.appliancestore.service;

import com.epam.appliancestore.dto.UserDto;
import com.epam.appliancestore.dto.UserRegistrationDto;

public interface UserService {
    UserDto register(UserRegistrationDto registrationDto);
    UserDto findByUsername(String username);
    UserDto findById(Long id);
}

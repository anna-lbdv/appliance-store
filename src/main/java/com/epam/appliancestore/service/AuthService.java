package com.epam.appliancestore.service;

import com.epam.appliancestore.dto.JwtResponseDto;
import com.epam.appliancestore.dto.LoginRequestDto;

public interface AuthService {
    JwtResponseDto login(LoginRequestDto loginRequestDto);
}

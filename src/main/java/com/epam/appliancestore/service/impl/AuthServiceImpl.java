package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.JwtResponseDto;
import com.epam.appliancestore.dto.LoginRequestDto;
import com.epam.appliancestore.security.CustomUserDetails;
import com.epam.appliancestore.security.JwtUtil;
import com.epam.appliancestore.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public JwtResponseDto login(LoginRequestDto loginRequestDto) {
        log.info("Processing login request for user: {}", loginRequestDto.getUsername());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.getUsername(),
                            loginRequestDto.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String jwt = jwtUtil.generateToken(userDetails);
            log.info("User {} successfully logged in.", loginRequestDto.getUsername());

            return new JwtResponseDto(jwt);
        } catch (AuthenticationException e) {
            log.warn("Login failed for user: {}", loginRequestDto.getUsername());
            throw e;
        }
    }
}

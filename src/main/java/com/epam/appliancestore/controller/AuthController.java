package com.epam.appliancestore.controller;

import com.epam.appliancestore.dto.JwtResponseDto;
import com.epam.appliancestore.dto.LoginRequestDto;
import com.epam.appliancestore.dto.UserRegistrationDto;
import com.epam.appliancestore.exception.UserAlreadyExistsException;
import com.epam.appliancestore.service.AuthService;
import com.epam.appliancestore.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    
    @Value("${server.ssl.key-store:}")
    private String sslKeyStore;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") @Valid UserRegistrationDto registrationDto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.register(registrationDto);
            return "redirect:/login?registered";
        } catch (UserAlreadyExistsException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequestDto());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("loginRequest") @Valid LoginRequestDto loginRequestDto,
                        BindingResult result,
                        HttpServletResponse response,
                        Model model) {
        if (result.hasErrors()) {
            return "login";
        }
        try {
            JwtResponseDto token = authService.login(loginRequestDto);
            boolean isSecure = sslKeyStore != null && !sslKeyStore.isEmpty();
            Cookie jwtCookie = new Cookie("JWT", token.getToken());
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(isSecure);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60);
            response.addCookie(jwtCookie);
            return "redirect:/";
        } catch (AuthenticationException e) {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        boolean isSecure = sslKeyStore != null && !sslKeyStore.isEmpty();
        Cookie jwtCookie = new Cookie("JWT", "");
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(isSecure);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);
        response.addCookie(jwtCookie);
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout";
    }
}

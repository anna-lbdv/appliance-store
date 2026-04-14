package com.epam.appliancestore.service.impl;

import com.epam.appliancestore.dto.UserDto;
import com.epam.appliancestore.dto.UserRegistrationDto;
import com.epam.appliancestore.dto.mapper.GenericMapper;
import com.epam.appliancestore.entity.Cart;
import com.epam.appliancestore.entity.Role;
import com.epam.appliancestore.entity.RoleEnum;
import com.epam.appliancestore.entity.User;
import com.epam.appliancestore.exception.ResourceNotFoundException;
import com.epam.appliancestore.exception.UserAlreadyExistsException;
import com.epam.appliancestore.repository.RoleRepository;
import com.epam.appliancestore.repository.UserRepository;
import com.epam.appliancestore.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final GenericMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDto register(UserRegistrationDto registrationDto) {
        log.info("Attempting to register a new user: {}", registrationDto.getUsername());
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            log.warn("Registration failed - username already exists: {}", registrationDto.getUsername());
            throw new UserAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists");
        }

        Role customerRole = roleRepository.findByName(RoleEnum.CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("Default role not found"));

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setRole(customerRole);

        Cart cart = new Cart();
        cart.setUser(user);
        user.setCart(cart);

        User savedUser = userRepository.save(user);
        log.info("Successfully registered user: {}", savedUser.getUsername());
        return mapper.toUserDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(mapper::toUserDto)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return userRepository.findById(id)
                .map(mapper::toUserDto)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}

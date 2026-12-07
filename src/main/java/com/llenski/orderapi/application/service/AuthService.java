package com.llenski.orderapi.application.service;

import com.llenski.orderapi.application.dto.AuthResponse;
import com.llenski.orderapi.application.dto.LoginRequest;
import com.llenski.orderapi.application.dto.RegisterRequest;
import com.llenski.orderapi.domain.model.Role;
import com.llenski.orderapi.domain.model.User;
import com.llenski.orderapi.infrastructure.persistence.UserRepository;
import com.llenski.orderapi.infrastructure.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("User already exists with email " + request.email());
        }
        User user = new User(request.name(), request.email(),
                passwordEncoder.encode(request.password()), Role.USER);
        userRepository.save(user);
        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
        return new AuthResponse(jwtService.generateToken(details), user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserDetails details = (UserDetails) auth.getPrincipal();
        String role = details.getAuthorities().stream().findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", "")).orElse("USER");
        return new AuthResponse(jwtService.generateToken(details), details.getUsername(), role);
    }
}

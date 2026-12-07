package com.llenski.orderapi.infrastructure.config;

import com.llenski.orderapi.domain.model.Role;
import com.llenski.orderapi.domain.model.User;
import com.llenski.orderapi.infrastructure.persistence.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Demo admin user, created on first startup only.
 * Email: admin@orderapi.com / Password: admin123
 * Change or remove this in production — it exists so the API is testable in 1 minute.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@orderapi.com").isEmpty()) {
            userRepository.save(new User("Admin", "admin@orderapi.com",
                    passwordEncoder.encode("admin123"), Role.ADMIN));
        }
    }
}

package com.clienthub.auth.config;

import com.clienthub.auth.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class LocalUserInitializer {
    @Bean ApplicationRunner localUser(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            seed(users, encoder, "analyst@example.com", "ANALYST", System.getenv("DEMO_PASSWORD"));
            seed(users, encoder, "reviewer@example.com", "ADMIN", System.getenv("REVIEWER_PASSWORD"));
        };
    }
    private void seed(UserRepository users, PasswordEncoder encoder, String email, String role, String password) {
        if (password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalStateException("Set DEMO_PASSWORD and REVIEWER_PASSWORD (12 characters minimum, 72 UTF-8 bytes maximum)");
        users.insertIfAbsent(
            email,encoder.encode(password),role);
    }
}

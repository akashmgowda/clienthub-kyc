package com.clienthub.auth;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class LocalUserInitializer {
    @Bean ApplicationRunner localUser(JdbcTemplate jdbc, PasswordEncoder encoder) {
        return args -> {
            seed(jdbc, encoder, "analyst@example.com", "ANALYST", System.getenv("DEMO_PASSWORD"));
            seed(jdbc, encoder, "reviewer@example.com", "ADMIN", System.getenv("REVIEWER_PASSWORD"));
        };
    }
    private void seed(JdbcTemplate jdbc, PasswordEncoder encoder, String email, String role, String password) {
        if (password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalStateException("Set DEMO_PASSWORD and REVIEWER_PASSWORD (12 characters minimum, 72 UTF-8 bytes maximum)");
        jdbc.update("INSERT INTO app_users(email,password_hash,role) VALUES (?,?,?) ON CONFLICT(email) DO NOTHING",
            email,encoder.encode(password),role);
    }
}

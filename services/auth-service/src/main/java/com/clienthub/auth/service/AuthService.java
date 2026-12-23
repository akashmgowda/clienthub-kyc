package com.clienthub.auth.service;

import com.clienthub.auth.dto.*;
import com.clienthub.auth.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    public AuthService(UserRepository users, PasswordEncoder passwords, JwtService jwt) {
        this.users=users; this.passwords=passwords; this.jwt=jwt;
    }
    public LoginResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) throw invalidCredentials();
        var user=users.findByEmailAndEnabledTrue(request.email().trim().toLowerCase(Locale.ROOT))
            .orElseThrow(AuthService::invalidCredentials);
        if (!passwords.matches(request.password(),user.getPasswordHash())) throw invalidCredentials();
        return new LoginResponse(jwt.generateToken(user),"Bearer",JwtService.EXPIRES_IN,user.getRole());
    }
    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
    }
}

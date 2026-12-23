package com.clienthub.auth.service;
import com.clienthub.auth.dto.LoginRequest;
import com.clienthub.auth.entity.User;
import com.clienthub.auth.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private final UserRepository users=mock(UserRepository.class);
    private final PasswordEncoder passwords=mock(PasswordEncoder.class);
    private final JwtService jwt=mock(JwtService.class);
    private final AuthService service=new AuthService(users,passwords,jwt);
    @Test void returnsTokenForValidCredentials() {
        var user=new User("a@example.com","hash","ANALYST",true);
        when(users.findByEmailAndEnabledTrue("a@example.com")).thenReturn(Optional.of(user));
        when(passwords.matches("password","hash")).thenReturn(true);
        when(jwt.generateToken(user)).thenReturn("token");
        var response=service.login(new LoginRequest("A@example.com","password"));
        assertEquals("token",response.accessToken());
        assertEquals("Bearer",response.tokenType());
        assertEquals(900,response.expiresIn());
        assertEquals("ANALYST",response.role());
    }
    @Test void rejectsUnknownUser() {
        when(users.findByEmailAndEnabledTrue("a@example.com")).thenReturn(Optional.empty());
        assertEquals(401,assertThrows(ResponseStatusException.class,()->service.login(new LoginRequest("a@example.com","password"))).getStatusCode().value());
        verifyNoInteractions(jwt,passwords);
    }
    @Test void rejectsWrongPassword() {
        when(users.findByEmailAndEnabledTrue("a@example.com")).thenReturn(Optional.of(new User("a@example.com","hash","ADMIN",true)));
        assertEquals(401,assertThrows(ResponseStatusException.class,()->service.login(new LoginRequest("a@example.com","wrong"))).getStatusCode().value());
        verifyNoInteractions(jwt);
    }
    @Test void rejectsPasswordExceedingBcryptUtf8Limit() {
        assertEquals(401,assertThrows(ResponseStatusException.class,()->service.login(new LoginRequest("a@example.com","é".repeat(40)))).getStatusCode().value());
        verifyNoInteractions(users,passwords,jwt);
    }
}

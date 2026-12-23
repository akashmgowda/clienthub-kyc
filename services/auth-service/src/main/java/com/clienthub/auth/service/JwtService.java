package com.clienthub.auth.service;

import com.clienthub.auth.entity.User;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    public static final int EXPIRES_IN = 900;
    private final JwtEncoder encoder;
    public JwtService(JwtEncoder encoder) { this.encoder=encoder; }
    public String generateToken(User user) {
        var now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("clienthub").subject(user.getEmail())
            .issuedAt(now).expiresAt(now.plusSeconds(EXPIRES_IN)).claim("role",user.getRole()).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
    }
}

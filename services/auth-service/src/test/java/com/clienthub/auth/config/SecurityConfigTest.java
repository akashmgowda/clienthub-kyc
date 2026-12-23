package com.clienthub.auth.config;

import java.time.Instant;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {
    private final SecurityConfig config=new SecurityConfig();

    @Test void rejectsTooShortSecret() {
        assertThrows(IllegalArgumentException.class,()->config.jwtKey(Base64.getEncoder().encodeToString(new byte[8])));
    }

    @Test void signsAndValidatesTokenAndRejectsWrongIssuer() {
        var key=config.jwtKey(Base64.getEncoder().encodeToString(new byte[32]));
        var encoder=config.jwtEncoder(key);
        var decoder=config.jwtDecoder(key);
        var now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("clienthub").subject("analyst@example.com").issuedAt(now).expiresAt(now.plusSeconds(900)).claim("role","ANALYST").build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        var jwt=encoder.encode(JwtEncoderParameters.from(header,claims));
        assertEquals("ANALYST",decoder.decode(jwt.getTokenValue()).getClaimAsString("role"));
        var wrong=JwtClaimsSet.builder().claims(map->map.putAll(claims.getClaims())).issuer("other").build();
        assertThrows(JwtException.class,()->decoder.decode(encoder.encode(JwtEncoderParameters.from(header,wrong)).getTokenValue()));
    }
}

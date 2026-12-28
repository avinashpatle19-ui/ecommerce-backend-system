package com.ecommerce.platform.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-key-that-is-long-enough-for-hs256";

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    void generatedTokenContainsSubjectAndIsValid() {
        String token = jwtService.generateToken("user@shop.com", "USER");

        assertEquals("user@shop.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, "user@shop.com"));
        assertFalse(jwtService.isTokenValid(token, "someone-else@shop.com"));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken("user@shop.com", "USER");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwtService.extractUsername(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1000);
        String token = shortLived.generateToken("user@shop.com", "USER");

        assertThrows(JwtException.class, () -> shortLived.extractUsername(token));
    }
}

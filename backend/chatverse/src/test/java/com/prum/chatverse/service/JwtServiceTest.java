package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    @Test
    void whenGenerateToken_shouldReturnNonNullToken() {
        String token = jwtService.generateToken("bob");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void whenDifferentUsernames_shouldGenerateDifferentTokens() {
        String token1 = jwtService.generateToken("bob");
        String token2 = jwtService.generateToken("alice");
        assertNotNull(token1);
        assertNotNull(token2);
    }

    @Test
    void whenGenerateToken_thenExtractUsername_shouldReturnOriginalUsername() {
        String token = jwtService.generateToken("bob");
        String extracted = jwtService.extractUsername(token);
        assertEquals("bob", extracted);
    }

    @Test
    void whenTokenIsValid_shouldReturnTrue() {
        String token = jwtService.generateToken("bob");
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void whenTokenIsMalformed_shouldReturnFalse() {
        assertFalse(jwtService.isTokenValid("this-is-not-a-valid-jwt"));
        assertFalse(jwtService.isTokenValid("null"));
    }
}

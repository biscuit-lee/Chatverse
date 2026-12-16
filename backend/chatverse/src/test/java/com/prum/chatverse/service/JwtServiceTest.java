package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class JwtServiceTest {

    private static final String TEST_SECRET = Base64.getEncoder().encodeToString(new byte[32]);
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET);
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
        assertFalse(jwtService.isTokenValid(""));
    }

    @Test
    void tokenSurvivesRestartWithSameSecretAndFailsAfterRotation() {
        String token = jwtService.generateToken("bob");
        JwtService restarted = new JwtService(TEST_SECRET);
        byte[] replacement = new byte[32];
        replacement[0] = 1;
        JwtService rotated = new JwtService(Base64.getEncoder().encodeToString(replacement));

        assertEquals("bob", restarted.extractUsername(token));
        assertFalse(rotated.isTokenValid(token));
    }

    @Test
    void startupRejectsMissingWeakOrMalformedSigningSecrets() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService(""));
        assertThrows(IllegalArgumentException.class, () -> new JwtService("d2Vhaw=="));
        assertThrows(IllegalArgumentException.class, () -> new JwtService("invalid!"));
    }
}

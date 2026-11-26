
package com.expensetracker.expensetracker.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private final String email = "sai@gmail.com";

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        // Set a valid Base64 secret (32 bytes)
        String secret = Base64.getEncoder().encodeToString(
                "0123456789abcdef0123456789abcdef".getBytes()
        );

        // Inject values into the private fields
        ReflectionTestUtils.setField(jwtService, "secret", secret);

        // Token validity: 60 seconds
        ReflectionTestUtils.setField(jwtService, "expiration", 60000L);
    }

    // 1. Test token generation
    @Test
    void testGenerateToken() {

        String token = jwtService.generateToken(email);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    // 2. Test email extraction
    @Test
    void testExtractEmail() {

        String token = jwtService.generateToken(email);

        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    // 3. Test valid, non-expired token
    @Test
    void testIsTokenValid() {

        String token = jwtService.generateToken(email);

        boolean result = jwtService.isTokenValid(token, email);

        assertTrue(result);
    }

    // 4. Test token with a different email
    @Test
    void testIsTokenValidWithWrongEmail() {

        String token = jwtService.generateToken(email);

        boolean result =
                jwtService.isTokenValid(token, "wrong@gmail.com");

        assertFalse(result);
    }

    // 5. Test non-expired token
    @Test
    void testIsTokenExpiredForValidToken() {

        String token = jwtService.generateToken(email);

        boolean result = jwtService.isTokenExpired(token);

        assertFalse(result);
    }

    // 6. Test expired token
    @Test
    void testExpiredTokenThrowsException() {

        // Set expiration to the past
        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);

        String expiredToken = jwtService.generateToken(email);

        assertThrows(ExpiredJwtException.class,
                () -> jwtService.isTokenExpired(expiredToken));
    }
}

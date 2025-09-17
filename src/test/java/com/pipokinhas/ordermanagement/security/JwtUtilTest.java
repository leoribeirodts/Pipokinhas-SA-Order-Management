package com.pipokinhas.ordermanagement.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Set test values using reflection to avoid @Value dependency issues
        ReflectionTestUtils.setField(jwtUtil, "secret", "testSecretKeyForJWTTokenGeneration2024ForTestingPurposes");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L); // 24 hours

        userDetails = new User("testuser", "password", new ArrayList<>());
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        // When
        String token = jwtUtil.generateToken(userDetails);

        // Then
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(token.startsWith("eyJ")); // JWT tokens start with eyJ
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        // Given
        String token = jwtUtil.generateToken(userDetails);

        // When
        String extractedUsername = jwtUtil.extractUsername(token);

        // Then
        assertEquals("testuser", extractedUsername);
    }

    @Test
    void extractExpiration_ShouldReturnFutureDate() {
        // Given
        String token = jwtUtil.generateToken(userDetails);

        // When
        Date expiration = jwtUtil.extractExpiration(token);

        // Then
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date())); // Should be in the future
    }

    @Test
    void validateToken_ShouldReturnTrue_WhenTokenIsValid() {
        // Given
        String token = jwtUtil.generateToken(userDetails);

        // When
        Boolean isValid = jwtUtil.validateToken(token, userDetails);

        // Then
        assertTrue(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenUsernameDoesNotMatch() {
        // Given
        String token = jwtUtil.generateToken(userDetails);
        UserDetails differentUser = new User("differentuser", "password", new ArrayList<>());

        // When
        Boolean isValid = jwtUtil.validateToken(token, differentUser);

        // Then
        assertFalse(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenTokenIsExpired() {
        // Given - Create JWT util with very short expiration
        JwtUtil shortExpirationJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "secret", "testSecretKeyForJWTTokenGeneration2024ForTestingPurposes");
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "expiration", 1L); // 1 millisecond

        String token = shortExpirationJwtUtil.generateToken(userDetails);

        // Wait for token to expire
        try {
            Thread.sleep(10); // Wait 10ms to ensure expiration
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            shortExpirationJwtUtil.validateToken(token, userDetails);
        });
    }

    @Test
    void extractUsername_ShouldThrowException_WhenTokenIsMalformed() {
        // Given
        String malformedToken = "invalid.token.here";

        // When & Then
        assertThrows(MalformedJwtException.class, () -> {
            jwtUtil.extractUsername(malformedToken);
        });
    }

    @Test
    void extractUsername_ShouldThrowException_WhenTokenIsEmpty() {
        // Given
        String emptyToken = "";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.extractUsername(emptyToken);
        });
    }

    @Test
    void extractUsername_ShouldThrowException_WhenTokenIsNull() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.extractUsername(null);
        });
    }

    @Test
    void generateToken_ShouldCreateDifferentTokensForSameUser() {
        // When
        String token1 = jwtUtil.generateToken(userDetails);

        // Wait a small amount to ensure different timestamp
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String token2 = jwtUtil.generateToken(userDetails);

        // Then
        assertNotEquals(token1, token2); // Tokens should be different due to timestamp

        // But both should extract the same username
        assertEquals(jwtUtil.extractUsername(token1), jwtUtil.extractUsername(token2));
    }

    @Test
    void validateToken_ShouldWorkWithDifferentUserDetails() {
        // Given
        UserDetails user1 = new User("user1", "password1", new ArrayList<>());
        UserDetails user2 = new User("user2", "password2", new ArrayList<>());

        String token1 = jwtUtil.generateToken(user1);
        String token2 = jwtUtil.generateToken(user2);

        // When & Then
        assertTrue(jwtUtil.validateToken(token1, user1));
        assertTrue(jwtUtil.validateToken(token2, user2));
        assertFalse(jwtUtil.validateToken(token1, user2));
        assertFalse(jwtUtil.validateToken(token2, user1));
    }

    @Test
    void tokenShouldContainCorrectClaims() {
        // Given
        String token = jwtUtil.generateToken(userDetails);

        // When
        String username = jwtUtil.extractUsername(token);
        Date expiration = jwtUtil.extractExpiration(token);

        // Then
        assertEquals("testuser", username);
        assertNotNull(expiration);

        // Expiration should be approximately 24 hours from now
        long expectedExpirationTime = System.currentTimeMillis() + 86400000L;
        long actualExpirationTime = expiration.getTime();
        long timeDifference = Math.abs(expectedExpirationTime - actualExpirationTime);

        // Allow 1 second difference for test execution time
        assertTrue(timeDifference < 1000, "Expiration time should be approximately 24 hours from creation");
    }
}
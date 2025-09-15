package com.simplesdental.product.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import com.simplesdental.product.model.User;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private Authentication authentication;
    
    private User userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new User();
        userDetails.setId(1L);
        userDetails.setEmail("test@example.com");
        userDetails.setPassword("password");
        userDetails.setRole("user");
    }

    @Test
    void testGenerateToken_WithNullJwtSecret_ShouldThrowException() {
        // Given
        when(authentication.getPrincipal()).thenReturn(userDetails);
        
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.generateToken(authentication);
        });
    }

    @Test
    void testGetUserIdFromJWT_WithNullJwtSecret_ShouldThrowException() {
        // Given
        String token = "some.token.here";
        
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.getUserIdFromJWT(token);
        });
    }

    @Test
    void testValidateToken_WithNullJwtSecret_ShouldThrowException() {
        // Given
        String token = "some.token.here";
        
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.validateToken(token);
        });
    }

    @Test
    void testValidateTokenWithInvalidToken_ShouldThrowException() {
        // Given
        String invalidToken = "invalid.token.here";

        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.validateToken(invalidToken);
        });
    }

    @Test
    void testValidateTokenWithNullToken_ShouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.validateToken(null);
        });
    }

    @Test
    void testValidateTokenWithEmptyToken_ShouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            jwtTokenProvider.validateToken("");
        });
    }
}
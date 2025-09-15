package com.simplesdental.product.controller;

import com.simplesdental.product.dto.LoginRequest;
import com.simplesdental.product.dto.LoginResponse;
import com.simplesdental.product.dto.RegisterRequest;
import com.simplesdental.product.dto.UserContextResponse;
import com.simplesdental.product.model.User;
import com.simplesdental.product.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerSimpleTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private LoginResponse loginResponse;
    private User testUser;
    private UserContextResponse userContextResponse;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");

        registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password");
        registerRequest.setRole("user");

        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setRole("user");

        loginResponse = new LoginResponse();
        loginResponse.setToken("jwt-token");
        loginResponse.setId(1L);
        loginResponse.setEmail("test@example.com");
        loginResponse.setRole("user");

        userContextResponse = new UserContextResponse();
        userContextResponse.setId(1L);
        userContextResponse.setEmail("test@example.com");
        userContextResponse.setRole("user");
    }

    @Test
    void login_ValidCredentials_ReturnsLoginResponse() {
        // Given
        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        // When
        ResponseEntity<?> result = authController.login(loginRequest);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void login_InvalidCredentials_ReturnsUnauthorized() {
        // Given
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        // When
        ResponseEntity<?> result = authController.login(loginRequest);

        // Then
        assertEquals(401, result.getStatusCode().value());
        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void register_ValidRequest_ReturnsCreatedUser() {
        // Given
        when(authService.register(any(RegisterRequest.class))).thenReturn(testUser);

        // When
        ResponseEntity<?> result = authController.register(registerRequest);

        // Then
        assertEquals(201, result.getStatusCode().value());
        assertNotNull(result.getBody());
        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void register_EmailAlreadyExists_ReturnsBadRequest() {
        // Given
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new RuntimeException("Email is already taken!"));

        // When
        ResponseEntity<?> result = authController.register(registerRequest);

        // Then
        assertEquals(400, result.getStatusCode().value());
        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void getContext_ValidUser_ReturnsUserContext() {
        // Given
        when(authService.getUserContext(1L)).thenReturn(userContextResponse);

        // When
        ResponseEntity<UserContextResponse> result = authController.getContext(testUser);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals(userContextResponse.getId(), result.getBody().getId());
        verify(authService).getUserContext(1L);
    }

    @Test
    void invalidateContext_ValidUser_ReturnsOk() {
        // When
        ResponseEntity<Void> result = authController.invalidateContext(testUser);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNull(result.getBody());
    }
}

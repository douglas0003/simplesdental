package com.simplesdental.product.service;

import com.simplesdental.product.dto.LoginRequest;
import com.simplesdental.product.dto.LoginResponse;
import com.simplesdental.product.dto.PasswordChangeRequest;
import com.simplesdental.product.dto.RegisterRequest;
import com.simplesdental.product.dto.UserContextResponse;
import com.simplesdental.product.model.User;
import com.simplesdental.product.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private PasswordChangeRequest passwordChangeRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword");
        testUser.setRole("user");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");

        registerRequest = new RegisterRequest();
        registerRequest.setName("New User");
        registerRequest.setEmail("new@example.com");
        registerRequest.setPassword("password");
        registerRequest.setRole("user");

        passwordChangeRequest = new PasswordChangeRequest();
        passwordChangeRequest.setCurrentPassword("oldPassword");
        passwordChangeRequest.setNewPassword("newPassword");
    }

    @Test
    void login_ValidCredentials_ReturnsLoginResponse() {
        // Given
        String expectedToken = "jwt-token";
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(tokenProvider.generateToken(authentication)).thenReturn(expectedToken);

        // When
        LoginResponse result = authService.login(loginRequest);

        // Then
        assertNotNull(result);
        assertEquals(expectedToken, result.getToken());
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(testUser.getRole(), result.getRole());
        assertEquals("Bearer", result.getType());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenProvider).generateToken(authentication);
    }

    @Test
    void register_NewUser_ReturnsUser() {
        // Given
        when(userService.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userService.save(any(User.class))).thenReturn(testUser);

        // When
        User result = authService.register(registerRequest);

        // Then
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        verify(userService).existsByEmail(registerRequest.getEmail());
        verify(userService).save(any(User.class));
    }

    @Test
    void register_ExistingEmail_ThrowsException() {
        // Given
        when(userService.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(registerRequest);
        });

        assertEquals("Email is already taken!", exception.getMessage());
        verify(userService).existsByEmail(registerRequest.getEmail());
        verify(userService, never()).save(any(User.class));
    }

    @Test
    void getUserContext_ValidUserId_ReturnsUserContext() {
        // Given
        Long userId = 1L;
        when(userService.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        UserContextResponse result = authService.getUserContext(userId);

        // Then
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(testUser.getRole(), result.getRole());
        verify(userService).findById(userId);
    }

    @Test
    void getUserContext_InvalidUserId_ThrowsException() {
        // Given
        Long userId = 999L;
        when(userService.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.getUserContext(userId);
        });

        assertEquals("User not found", exception.getMessage());
        verify(userService).findById(userId);
    }

    @Test
    void changePassword_ValidCurrentPassword_UpdatesPassword() {
        // Given
        Long userId = 1L;
        when(userService.findById(userId)).thenReturn(Optional.of(testUser));
        when(userService.checkPassword(testUser, passwordChangeRequest.getCurrentPassword())).thenReturn(true);
        when(userService.updatePassword(testUser, passwordChangeRequest.getNewPassword())).thenReturn(testUser);

        // When
        authService.changePassword(userId, passwordChangeRequest);

        // Then
        verify(userService).findById(userId);
        verify(userService).checkPassword(testUser, passwordChangeRequest.getCurrentPassword());
        verify(userService).updatePassword(testUser, passwordChangeRequest.getNewPassword());
    }

    @Test
    void changePassword_InvalidCurrentPassword_ThrowsException() {
        // Given
        Long userId = 1L;
        when(userService.findById(userId)).thenReturn(Optional.of(testUser));
        when(userService.checkPassword(testUser, passwordChangeRequest.getCurrentPassword())).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.changePassword(userId, passwordChangeRequest);
        });

        assertEquals("Current password is incorrect", exception.getMessage());
        verify(userService).findById(userId);
        verify(userService).checkPassword(testUser, passwordChangeRequest.getCurrentPassword());
        verify(userService, never()).updatePassword(any(User.class), anyString());
    }

    @Test
    void changePassword_UserNotFound_ThrowsException() {
        // Given
        Long userId = 999L;
        when(userService.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.changePassword(userId, passwordChangeRequest);
        });

        assertEquals("User not found", exception.getMessage());
        verify(userService).findById(userId);
        verify(userService, never()).checkPassword(any(User.class), anyString());
        verify(userService, never()).updatePassword(any(User.class), anyString());
    }
}

package com.simplesdental.product.controller;

import com.simplesdental.product.dto.ErrorResponse;
import com.simplesdental.product.dto.PasswordChangeRequest;
import com.simplesdental.product.dto.SuccessResponse;
import com.simplesdental.product.model.User;
import com.simplesdental.product.service.AuthService;
import com.simplesdental.product.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private User currentUser;
    private PasswordChangeRequest passwordChangeRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword");
        testUser.setRole("user");

        currentUser = new User();
        currentUser.setId(2L);
        currentUser.setName("Current User");
        currentUser.setEmail("current@example.com");
        currentUser.setPassword("hashedPassword");
        currentUser.setRole("admin");

        passwordChangeRequest = new PasswordChangeRequest();
        passwordChangeRequest.setCurrentPassword("oldPassword");
        passwordChangeRequest.setNewPassword("newPassword");
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Given
        List<User> users = Arrays.asList(testUser, currentUser);
        when(userService.findAll()).thenReturn(users);

        // When
        ResponseEntity<List<User>> result = userController.getAllUsers();

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals(2, result.getBody().size());
        verify(userService).findAll();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        ResponseEntity<User> result = userController.getUserById(1L);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals("Test User", result.getBody().getName());
        verify(userService).findById(1L);
    }

    @Test
    void getUserById_WhenUserNotExists_ShouldReturnNotFound() {
        // Given
        when(userService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<User> result = userController.getUserById(999L);

        // Then
        assertEquals(404, result.getStatusCode().value());
        assertNull(result.getBody());
        verify(userService).findById(999L);
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateAndReturnUser() {
        // Given
        User updatedUser = new User();
        updatedUser.setName("Updated User");
        updatedUser.setEmail("updated@example.com");
        updatedUser.setRole("user");

        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(userService.save(any(User.class))).thenReturn(updatedUser);

        // When
        ResponseEntity<User> result = userController.updateUser(1L, updatedUser);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertEquals("Updated User", result.getBody().getName());
        verify(userService).findById(1L);
        verify(userService).save(any(User.class));
    }

    @Test
    void updateUser_WhenUserNotExists_ShouldReturnNotFound() {
        // Given
        User updatedUser = new User();
        updatedUser.setName("Updated User");

        when(userService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<User> result = userController.updateUser(999L, updatedUser);

        // Then
        assertEquals(404, result.getStatusCode().value());
        assertNull(result.getBody());
        verify(userService).findById(999L);
        verify(userService, never()).save(any(User.class));
    }

    @Test
    void deleteUser_WhenUserExists_ShouldDeleteAndReturnNoContent() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        doNothing().when(userService).deleteById(1L);

        // When
        ResponseEntity<Void> result = userController.deleteUser(1L);

        // Then
        assertEquals(204, result.getStatusCode().value());
        assertNull(result.getBody());
        verify(userService).findById(1L);
        verify(userService).deleteById(1L);
    }

    @Test
    void deleteUser_WhenUserNotExists_ShouldReturnNotFound() {
        // Given
        when(userService.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Void> result = userController.deleteUser(999L);

        // Then
        assertEquals(404, result.getStatusCode().value());
        assertNull(result.getBody());
        verify(userService).findById(999L);
        verify(userService, never()).deleteById(anyLong());
    }

    @Test
    void changePassword_ValidRequest_ShouldReturnSuccess() {
        // Given
        doNothing().when(authService).changePassword(2L, passwordChangeRequest);

        // When
        ResponseEntity<?> result = userController.changePassword(passwordChangeRequest, currentUser);

        // Then
        assertEquals(200, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertTrue(result.getBody() instanceof SuccessResponse);
        assertEquals("Password changed successfully", ((SuccessResponse) result.getBody()).getMessage());
        verify(authService).changePassword(2L, passwordChangeRequest);
    }

    @Test
    void changePassword_InvalidCurrentPassword_ShouldReturnBadRequest() {
        // Given
        doThrow(new RuntimeException("Current password is incorrect"))
                .when(authService).changePassword(2L, passwordChangeRequest);

        // When
        ResponseEntity<?> result = userController.changePassword(passwordChangeRequest, currentUser);

        // Then
        assertEquals(400, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertTrue(result.getBody() instanceof ErrorResponse);
        assertEquals("Current password is incorrect", ((ErrorResponse) result.getBody()).getError());
        verify(authService).changePassword(2L, passwordChangeRequest);
    }
}

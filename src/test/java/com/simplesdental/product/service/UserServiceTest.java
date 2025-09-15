package com.simplesdental.product.service;

import com.simplesdental.product.model.User;
import com.simplesdental.product.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword");
        testUser.setRole("user");
    }

    @Test
    void loadUserByUsername_ValidEmail_ReturnsUserDetails() {
        // Given
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));

        // When
        UserDetails result = userService.loadUserByUsername(testUser.getEmail());

        // Then
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getUsername());
        verify(userRepository).findByEmail(testUser.getEmail());
    }

    @Test
    void loadUserByUsername_InvalidEmail_ThrowsUsernameNotFoundException() {
        // Given
        String invalidEmail = "invalid@example.com";
        when(userRepository.findByEmail(invalidEmail)).thenReturn(Optional.empty());

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername(invalidEmail);
        });

        assertEquals("User not found with email: " + invalidEmail, exception.getMessage());
        verify(userRepository).findByEmail(invalidEmail);
    }

    @Test
    void loadUserById_ValidId_ReturnsUserDetails() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        UserDetails result = userService.loadUserById(userId);

        // Then
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getUsername());
        verify(userRepository).findById(userId);
    }

    @Test
    void loadUserById_InvalidId_ThrowsUsernameNotFoundException() {
        // Given
        Long invalidId = 999L;
        when(userRepository.findById(invalidId)).thenReturn(Optional.empty());

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserById(invalidId);
        });

        assertEquals("User not found with id: " + invalidId, exception.getMessage());
        verify(userRepository).findById(invalidId);
    }

    @Test
    void findAll_ReturnsAllUsers() {
        // Given
        List<User> users = Arrays.asList(testUser, new User());
        when(userRepository.findAll()).thenReturn(users);

        // When
        List<User> result = userService.findAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void findById_ValidId_ReturnsUser() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findById(userId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testUser.getId(), result.get().getId());
        verify(userRepository).findById(userId);
    }

    @Test
    void findByEmail_ValidEmail_ReturnsUser() {
        // Given
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findByEmail(testUser.getEmail());

        // Then
        assertTrue(result.isPresent());
        assertEquals(testUser.getEmail(), result.get().getEmail());
        verify(userRepository).findByEmail(testUser.getEmail());
    }

    @Test
    void existsByEmail_ExistingEmail_ReturnsTrue() {
        // Given
        when(userRepository.existsByEmail(testUser.getEmail())).thenReturn(true);

        // When
        boolean result = userService.existsByEmail(testUser.getEmail());

        // Then
        assertTrue(result);
        verify(userRepository).existsByEmail(testUser.getEmail());
    }

    @Test
    void existsByEmail_NonExistingEmail_ReturnsFalse() {
        // Given
        String nonExistingEmail = "nonexisting@example.com";
        when(userRepository.existsByEmail(nonExistingEmail)).thenReturn(false);

        // When
        boolean result = userService.existsByEmail(nonExistingEmail);

        // Then
        assertFalse(result);
        verify(userRepository).existsByEmail(nonExistingEmail);
    }

    @Test
    void save_NewUser_EncodesPasswordAndSaves() {
        // Given
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("new@example.com");
        newUser.setPassword("rawPassword");
        newUser.setRole("user");

        String encodedPassword = "encodedPassword";
        when(passwordEncoder.encode("rawPassword")).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // When
        User result = userService.save(newUser);

        // Then
        assertNotNull(result);
        verify(passwordEncoder).encode("rawPassword");
        verify(userRepository).save(newUser);
    }

    @Test
    void save_ExistingUser_DoesNotEncodePassword() {
        // Given
        testUser.setId(1L); // Existing user
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.save(testUser);

        // Then
        assertNotNull(result);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository).save(testUser);
    }

    @Test
    void updatePassword_ValidUser_UpdatesPassword() {
        // Given
        String newPassword = "newPassword";
        String encodedPassword = "encodedNewPassword";
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedPassword);
        when(userRepository.save(testUser)).thenReturn(testUser);

        // When
        User result = userService.updatePassword(testUser, newPassword);

        // Then
        assertNotNull(result);
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(testUser);
    }

    @Test
    void checkPassword_ValidPassword_ReturnsTrue() {
        // Given
        String rawPassword = "password";
        when(passwordEncoder.matches(rawPassword, testUser.getPassword())).thenReturn(true);

        // When
        boolean result = userService.checkPassword(testUser, rawPassword);

        // Then
        assertTrue(result);
        verify(passwordEncoder).matches(rawPassword, testUser.getPassword());
    }

    @Test
    void checkPassword_InvalidPassword_ReturnsFalse() {
        // Given
        String wrongPassword = "wrongPassword";
        when(passwordEncoder.matches(wrongPassword, testUser.getPassword())).thenReturn(false);

        // When
        boolean result = userService.checkPassword(testUser, wrongPassword);

        // Then
        assertFalse(result);
        verify(passwordEncoder).matches(wrongPassword, testUser.getPassword());
    }

    @Test
    void deleteById_ValidId_DeletesUser() {
        // Given
        Long userId = 1L;

        // When
        userService.deleteById(userId);

        // Then
        verify(userRepository).deleteById(userId);
    }
}

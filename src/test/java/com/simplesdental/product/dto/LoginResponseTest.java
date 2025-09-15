package com.simplesdental.product.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseTest {

    private LoginResponse loginResponse;

    @BeforeEach
    void setUp() {
        loginResponse = new LoginResponse();
        loginResponse.setToken("jwt-token");
        loginResponse.setId(1L);
        loginResponse.setEmail("test@example.com");
        loginResponse.setRole("user");
        loginResponse.setType("Bearer");
    }

    @Test
    void testGettersAndSetters() {
        assertEquals("jwt-token", loginResponse.getToken());
        assertEquals(1L, loginResponse.getId());
        assertEquals("test@example.com", loginResponse.getEmail());
        assertEquals("user", loginResponse.getRole());
        assertEquals("Bearer", loginResponse.getType());
    }

    @Test
    void testDefaultConstructor() {
        LoginResponse newLoginResponse = new LoginResponse();
        assertNull(newLoginResponse.getToken());
        assertNull(newLoginResponse.getId());
        assertNull(newLoginResponse.getEmail());
        assertNull(newLoginResponse.getRole());
        assertEquals("Bearer", newLoginResponse.getType()); // Default value is "Bearer"
    }

    @Test
    void testWithNullValues() {
        loginResponse.setToken(null);
        loginResponse.setId(null);
        loginResponse.setEmail(null);
        loginResponse.setRole(null);
        loginResponse.setType(null);
        assertNull(loginResponse.getToken());
        assertNull(loginResponse.getId());
        assertNull(loginResponse.getEmail());
        assertNull(loginResponse.getRole());
        assertNull(loginResponse.getType());
    }

    @Test
    void testWithDifferentValues() {
        loginResponse.setToken("new-token");
        loginResponse.setId(2L);
        loginResponse.setEmail("new@example.com");
        loginResponse.setRole("admin");
        loginResponse.setType("JWT");
        assertEquals("new-token", loginResponse.getToken());
        assertEquals(2L, loginResponse.getId());
        assertEquals("new@example.com", loginResponse.getEmail());
        assertEquals("admin", loginResponse.getRole());
        assertEquals("JWT", loginResponse.getType());
    }
}

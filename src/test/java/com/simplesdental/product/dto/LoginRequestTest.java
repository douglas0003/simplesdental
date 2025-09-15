package com.simplesdental.product.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");
    }

    @Test
    void testGettersAndSetters() {
        assertEquals("test@example.com", loginRequest.getEmail());
        assertEquals("password", loginRequest.getPassword());
    }

    @Test
    void testDefaultConstructor() {
        LoginRequest newLoginRequest = new LoginRequest();
        assertNull(newLoginRequest.getEmail());
        assertNull(newLoginRequest.getPassword());
    }

    @Test
    void testWithNullValues() {
        loginRequest.setEmail(null);
        loginRequest.setPassword(null);
        assertNull(loginRequest.getEmail());
        assertNull(loginRequest.getPassword());
    }

    @Test
    void testWithEmptyValues() {
        loginRequest.setEmail("");
        loginRequest.setPassword("");
        assertEquals("", loginRequest.getEmail());
        assertEquals("", loginRequest.getPassword());
    }
}

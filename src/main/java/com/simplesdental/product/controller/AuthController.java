package com.simplesdental.product.controller;

import com.simplesdental.product.dto.*;
import com.simplesdental.product.model.User;
import com.simplesdental.product.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login successful",
            content = @Content(mediaType = "application/json", 
                schema = @Schema(implementation = LoginResponse.class),
                examples = @ExampleObject(value = "{\"token\":\"eyJhbGciOiJIUzI1NiJ9...\",\"type\":\"Bearer\",\"id\":1,\"email\":\"contato@simplesdental.com\",\"role\":\"admin\"}"))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"error\":\"Invalid email or password\"}"))),
        @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"error\":\"Email is required\"}")))
    })
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            logger.info("Login attempt for email: {}", loginRequest.getEmail());
            LoginResponse response = authService.login(loginRequest);
            logger.info("Login successful for user: {}", loginRequest.getEmail());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            logger.error("Login failed for email: {}", loginRequest.getEmail(), ex);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid email or password"));
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Register a new user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User registered successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = User.class),
                examples = @ExampleObject(value = "{\"id\":2,\"name\":\"John Doe\",\"email\":\"john@example.com\",\"role\":\"user\"}"))),
        @ApiResponse(responseCode = "400", description = "Email already exists or validation error",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\"error\":\"Email is already taken!\"}"))),
        @ApiResponse(responseCode = "403", description = "Registration not allowed for this role")
    })
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            logger.info("Registration attempt for email: {}", registerRequest.getEmail());
            User user = authService.register(registerRequest);
            logger.info("Registration successful for user: {}", registerRequest.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (RuntimeException ex) {
            logger.error("Registration failed for email: {}", registerRequest.getEmail(), ex);
            return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/context")
    @Operation(summary = "Get user context", description = "Get current authenticated user information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User context retrieved successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = UserContextResponse.class),
                examples = @ExampleObject(value = "{\"id\":1,\"email\":\"contato@simplesdental.com\",\"role\":\"admin\"}"))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token")
    })
    public ResponseEntity<UserContextResponse> getContext(@AuthenticationPrincipal User currentUser) {
        logger.debug("Getting context for user: {}", currentUser.getEmail());
        UserContextResponse response = authService.getUserContext(currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/context/invalidate")
    @Operation(summary = "Invalidate user context cache", description = "Clear cached user context data")
    @CacheEvict(value = "userContext", key = "#currentUser.id")
    public ResponseEntity<Void> invalidateContext(@AuthenticationPrincipal User currentUser) {
        logger.info("Cache invalidated for user: {}", currentUser.getEmail());
        return ResponseEntity.ok().build();
    }
}

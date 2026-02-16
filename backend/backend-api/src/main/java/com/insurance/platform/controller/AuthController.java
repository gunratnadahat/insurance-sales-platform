package com.insurance.platform.controller;

import com.insurance.platform.dto.*;
import com.insurance.platform.security.SecurityUser;
import com.insurance.platform.service.JwtService;
import com.insurance.platform.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Authentication
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "APIs for user authentication and registration")
public class AuthController {
    
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Creates a new user account")
    public ResponseEntity<ApiResponse<UserDTO>> register(
            @Valid @RequestBody UserCreateDTO createDTO
    ) {
        log.info("REST: User registration request for email: {}", createDTO.getEmail());
        
        UserDTO user = userService.registerUser(createDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", user));
    }
    
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user and returns JWT token")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO loginRequest
    ) {
        log.info("REST: Login request for email: {}", loginRequest.getEmail());
        
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            // Get authenticated user
            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            
            // Generate JWT token
            String token = jwtService.generateToken(securityUser);
            
            // Update last login time
            userService.updateLastLogin(loginRequest.getEmail());
            
            // Get user details
            UserDTO userDTO = userService.getUserByEmail(loginRequest.getEmail());
            
            // Create response
            LoginResponseDTO response = LoginResponseDTO.of(
                    token,
                    jwtService.getExpirationSeconds(),
                    userDTO
            );
            
            log.info("User logged in successfully: {}", loginRequest.getEmail());
            
            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
            
        } catch (Exception e) {
            log.error("Login failed for email {}: {}", loginRequest.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid email or password"));
        }
    }
    
    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the currently authenticated user's profile")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser(
            @AuthenticationPrincipal SecurityUser securityUser
    ) {
        log.info("REST: Get current user request");
        
        UserDTO user = userService.getUserByEmail(securityUser.getUsername());
        
        return ResponseEntity.ok(ApiResponse.success(user));
    }
}

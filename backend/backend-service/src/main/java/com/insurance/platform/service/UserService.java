package com.insurance.platform.service;

import com.insurance.platform.dto.UserCreateDTO;
import com.insurance.platform.dto.UserDTO;
import com.insurance.platform.dto.UserUpdateDTO;
import com.insurance.platform.entity.User;
import com.insurance.platform.enums.UserRole;
import com.insurance.platform.enums.UserStatus;
import com.insurance.platform.exception.ResourceNotFoundException;
import com.insurance.platform.mapper.UserMapper;
import com.insurance.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for user management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Register a new user
     */
    public UserDTO registerUser(UserCreateDTO createDTO) {
        log.info("Registering new user: {}", createDTO.getEmail());
        
        // Check if email already exists
        if (userRepository.existsByEmail(createDTO.getEmail())) {
            throw new RuntimeException("Email already registered: " + createDTO.getEmail());
        }
        
        // Convert DTO to entity
        User user = userMapper.toEntity(createDTO);
        
        // Hash password
        user.setPasswordHash(passwordEncoder.encode(createDTO.getPassword()));
        
        // Set default role if not provided
        if (user.getRole() == null) {
            user.setRole(UserRole.AGENT);
        }
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());
        
        return userMapper.toDTO(savedUser);
    }
    
    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserDTO getUserById(UUID id) {
        log.debug("Fetching user with ID: {}", id);
        User user = findUserOrThrow(id);
        return userMapper.toDTO(user);
    }
    
    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email) {
        log.debug("Fetching user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toDTO(user);
    }
    
    /**
     * Get all users with pagination
     */
    @Transactional(readOnly = true)
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination");
        return userRepository.findAll(pageable)
                .map(userMapper::toDTO);
    }
    
    /**
     * Get users by role
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getUsersByRole(UserRole role) {
        log.debug("Fetching users with role: {}", role);
        return userMapper.toDTOList(userRepository.findByRole(role));
    }
    
    /**
     * Update user profile
     */
    public UserDTO updateUser(UUID id, UserUpdateDTO updateDTO) {
        log.info("Updating user with ID: {}", id);
        
        User user = findUserOrThrow(id);
        
        // Update basic fields
        userMapper.updateEntityFromDTO(updateDTO, user);
        
        // Update password if provided
        if (updateDTO.getPassword() != null && !updateDTO.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(updateDTO.getPassword()));
            log.debug("Password updated for user: {}", id);
        }
        
        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", id);
        
        return userMapper.toDTO(updatedUser);
    }
    
    /**
     * Update user role (admin only)
     */
    public UserDTO updateUserRole(UUID id, UserRole newRole) {
        log.info("Updating role for user {} to {}", id, newRole);
        
        User user = findUserOrThrow(id);
        user.setRole(newRole);
        User updatedUser = userRepository.save(user);
        
        log.info("User role updated successfully");
        return userMapper.toDTO(updatedUser);
    }
    
    /**
     * Update user status
     */
    public UserDTO updateUserStatus(UUID id, UserStatus newStatus) {
        log.info("Updating status for user {} to {}", id, newStatus);
        
        User user = findUserOrThrow(id);
        user.setStatus(newStatus);
        User updatedUser = userRepository.save(user);
        
        log.info("User status updated successfully");
        return userMapper.toDTO(updatedUser);
    }
    
    /**
     * Delete user
     */
    public void deleteUser(UUID id) {
        log.info("Deleting user: {}", id);
        
        User user = findUserOrThrow(id);
        userRepository.delete(user);
        
        log.info("User deleted successfully: {}", id);
    }
    
    /**
     * Update last login time
     */
    public void updateLastLogin(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setLastLoginAt(OffsetDateTime.now());
            userRepository.save(user);
        });
    }
    
    /**
     * Get current authenticated user
     */
    @Transactional(readOnly = true)
    public UserDTO getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return getUserByEmail(email);
    }
    
    /**
     * Find user by ID or throw exception
     */
    public User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}

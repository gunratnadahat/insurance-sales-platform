package com.insurance.platform.mapper;

import com.insurance.platform.dto.UserCreateDTO;
import com.insurance.platform.dto.UserDTO;
import com.insurance.platform.dto.UserUpdateDTO;
import com.insurance.platform.entity.User;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for User entity and DTOs
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {
    
    /**
     * Convert User entity to UserDTO (excludes password)
     */
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserDTO toDTO(User user);
    
    /**
     * Convert list of User entities to list of UserDTOs
     */
    List<UserDTO> toDTOList(List<User> users);
    
    /**
     * Convert UserCreateDTO to User entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true) // Will be set by service after hashing
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(UserCreateDTO createDTO);
    
    /**
     * Update User entity from UserUpdateDTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true) // Email cannot be changed
    @Mapping(target = "passwordHash", ignore = true) // Handled separately if password provided
    @Mapping(target = "role", ignore = true) // Role updated separately
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDTO(UserUpdateDTO updateDTO, @MappingTarget User user);
}

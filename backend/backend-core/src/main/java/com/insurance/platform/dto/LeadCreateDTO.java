package com.insurance.platform.dto;

import com.insurance.platform.enums.LeadSource;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Map;

/**
 * DTO for creating new leads
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadCreateDTO {
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;
    
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Phone number must be valid")
    private String phone;
    
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 100, message = "Age must not exceed 100")
    private Integer age;
    
    @Size(max = 100, message = "Occupation must not exceed 100 characters")
    private String occupation;
    
    @Positive(message = "Annual income must be positive")
    private BigDecimal annualIncome;
    
    @Min(value = 0, message = "Dependents cannot be negative")
    private Integer dependents;
    
    @NotNull(message = "Lead source is required")
    private LeadSource source;
    
    private LocalTime preferredCallTime;
    
    @Size(max = 10, message = "Preferred language code must not exceed 10 characters")
    private String preferredLanguage;
    
    private String address;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;
    
    @Pattern(regexp = "^[0-9]{5,10}$", message = "Pincode must be valid")
    private String pincode;
    
    private String notes;
    
    private Map<String, Object> metadata;
}

package com.insurance.platform.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for creating new products
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateDTO {
    
    @NotNull(message = "Category ID is required")
    private UUID categoryId;
    
    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    private String name;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @Size(max = 500, message = "Short description must not exceed 500 characters")
    private String shortDescription;
    
    // Premium and coverage
    @Positive(message = "Minimum premium must be positive")
    private BigDecimal minPremium;
    
    @Positive(message = "Maximum premium must be positive")
    private BigDecimal maxPremium;
    
    @Positive(message = "Minimum coverage must be positive")
    private BigDecimal minCoverage;
    
    @Positive(message = "Maximum coverage must be positive")
    private BigDecimal maxCoverage;
    
    private String premiumCalculationFormula;
    
    // Eligibility
    @Min(value = 18, message = "Minimum age must be at least 18")
    private Integer minAge;
    
    @Max(value = 100, message = "Maximum age must not exceed 100")
    private Integer maxAge;
    
    @Positive(message = "Minimum income must be positive")
    private BigDecimal minIncome;
    
    private Map<String, Object> eligibilityCriteria;
    
    // Features
    private List<String> keyBenefits;
    private List<String> exclusions;
    private Map<String, Object> features;
    
    // Policy details
    @Min(value = 1, message = "Minimum policy term must be at least 1 year")
    private Integer policyTermMin;
    
    @Min(value = 1, message = "Maximum policy term must be at least 1 year")
    private Integer policyTermMax;
    
    @Min(value = 0, message = "Waiting period cannot be negative")
    private Integer waitingPeriodDays;
    
    // Admin
    private Boolean isFeatured;
    private List<String> tags;
}

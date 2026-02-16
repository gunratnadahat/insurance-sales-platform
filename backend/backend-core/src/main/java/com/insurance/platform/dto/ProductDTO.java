package com.insurance.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for Product entity - used for responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private UUID id;
    private UUID categoryId;
    private String categoryName;
    private String name;
    private String description;
    private String shortDescription;
    
    // Premium and coverage
    private BigDecimal minPremium;
    private BigDecimal maxPremium;
    private BigDecimal minCoverage;
    private BigDecimal maxCoverage;
    private String premiumCalculationFormula;
    
    // Eligibility
    private Integer minAge;
    private Integer maxAge;
    private BigDecimal minIncome;
    private Map<String, Object> eligibilityCriteria;
    
    // Features
    private List<String> keyBenefits;
    private List<String> exclusions;
    private Map<String, Object> features;
    
    // Policy details
    private Integer policyTermMin;
    private Integer policyTermMax;
    private Integer waitingPeriodDays;
    
    // Admin
    private Boolean isActive;
    private Boolean isFeatured;
    private List<String> tags;
    
    // Metadata
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    
    // For similarity search results
    private Double similarityScore;
}

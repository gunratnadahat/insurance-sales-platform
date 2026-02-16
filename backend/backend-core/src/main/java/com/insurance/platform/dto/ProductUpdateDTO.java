package com.insurance.platform.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTO for updating existing products
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateDTO {
    
    @Size(max = 200)
    private String name;
    
    private String description;
    
    @Size(max = 500)
    private String shortDescription;
    
    @Positive
    private BigDecimal minPremium;
    
    @Positive
    private BigDecimal maxPremium;
    
    @Positive
    private BigDecimal minCoverage;
    
    @Positive
    private BigDecimal maxCoverage;
    
    private String premiumCalculationFormula;
    
    @Min(18)
    private Integer minAge;
    
    @Max(100)
    private Integer maxAge;
    
    @Positive
    private BigDecimal minIncome;
    
    private Map<String, Object> eligibilityCriteria;
    private List<String> keyBenefits;
    private List<String> exclusions;
    private Map<String, Object> features;
    
    @Min(1)
    private Integer policyTermMin;
    
    @Min(1)
    private Integer policyTermMax;
    
    @Min(0)
    private Integer waitingPeriodDays;
    
    private Boolean isActive;
    private Boolean isFeatured;
    private List<String> tags;
}

package com.insurance.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for requesting product recommendations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRequestDTO {
    
    @NotBlank(message = "User needs description is required")
    private String needsDescription;
    
    private Integer age;
    private Integer dependents;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private BigDecimal desiredCoverage;
    private Integer policyTermYears;
    
    private Integer maxResults;
}

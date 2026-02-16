package com.insurance.platform.dto;

import com.insurance.platform.enums.LeadSource;
import com.insurance.platform.enums.LeadStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for Lead entity - used for responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadDTO {
    private UUID id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private Integer age;
    private String occupation;
    private BigDecimal annualIncome;
    private Integer dependents;
    private LeadStatus status;
    private LeadSource source;
    private LocalTime preferredCallTime;
    private String preferredLanguage;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String notes;
    private Map<String, Object> metadata;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}

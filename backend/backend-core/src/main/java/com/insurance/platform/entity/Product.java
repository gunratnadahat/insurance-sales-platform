package com.insurance.platform.entity;

import com.pgvector.PGvector;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_products_category", columnList = "category_id"),
    @Index(name = "idx_products_active", columnList = "is_active"),
    @Index(name = "idx_products_featured", columnList = "is_featured")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @NotBlank
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @NotBlank
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "min_premium", precision = 10, scale = 2)
    private BigDecimal minPremium;

    @Column(name = "max_premium", precision = 10, scale = 2)
    private BigDecimal maxPremium;

    @Column(name = "min_coverage", precision = 15, scale = 2)
    private BigDecimal minCoverage;

    @Column(name = "max_coverage", precision = 15, scale = 2)
    private BigDecimal maxCoverage;

    @Column(name = "premium_calculation_formula", columnDefinition = "TEXT")
    private String premiumCalculationFormula;

    @Column(name = "min_age")
    private Integer minAge;

    @Column(name = "max_age")
    private Integer maxAge;

    @Column(name = "min_income", precision = 12, scale = 2)
    private BigDecimal minIncome;

    @Type(JsonBinaryType.class)
    @Column(name = "eligibility_criteria", columnDefinition = "jsonb")
    private Map<String, Object> eligibilityCriteria;

    @Column(name = "key_benefits", columnDefinition = "text[]")
    private String[] keyBenefits;

    @Column(name = "exclusions", columnDefinition = "text[]")
    private String[] exclusions;

    @Type(JsonBinaryType.class)
    @Column(name = "features", columnDefinition = "jsonb")
    private Map<String, Object> features;

    @Column(name = "policy_term_min")
    private Integer policyTermMin;

    @Column(name = "policy_term_max")
    private Integer policyTermMax;

    @Column(name = "waiting_period_days")
    @Builder.Default
    private Integer waitingPeriodDays = 0;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "tags", columnDefinition = "text[]")
    private String[] tags;

    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private PGvector embedding;
}

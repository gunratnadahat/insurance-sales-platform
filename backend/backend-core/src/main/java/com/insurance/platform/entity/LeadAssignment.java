package com.insurance.platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

/**
 * Entity for tracking lead assignments to agents
 */
@Entity
@Table(name = "lead_assignments", indexes = {
    @Index(name = "idx_lead_assignments_lead", columnList = "lead_id"),
    @Index(name = "idx_lead_assignments_agent", columnList = "agent_id"),
    @Index(name = "idx_lead_assignments_active", columnList = "is_active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeadAssignment extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private User agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}

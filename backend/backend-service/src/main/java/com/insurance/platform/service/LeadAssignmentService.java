package com.insurance.platform.service;

import com.insurance.platform.entity.Lead;
import com.insurance.platform.entity.LeadAssignment;
import com.insurance.platform.entity.User;
import com.insurance.platform.enums.ActivityType;
import com.insurance.platform.exception.ResourceNotFoundException;
import com.insurance.platform.repository.LeadAssignmentRepository;
import com.insurance.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing lead assignments to agents
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeadAssignmentService {
    
    private final LeadAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    
    /**
     * Assign a lead to an agent
     */
    public LeadAssignment assignLeadToAgent(Lead lead, UUID agentId, User assignedBy) {
        log.info("Assigning lead {} to agent {}", lead.getId(), agentId);
        
        // Find agent
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", agentId));
        
        // Check if already assigned
        assignmentRepository.findByLeadAndAgentAndIsActiveTrue(lead, agent)
                .ifPresent(existing -> {
                    log.debug("Lead already assigned to this agent");
                    return;
                });
        
        // Deactivate existing assignments
        List<LeadAssignment> existingAssignments = 
                assignmentRepository.findByLeadAndIsActiveTrue(lead);
        existingAssignments.forEach(assignment -> assignment.setIsActive(false));
        assignmentRepository.saveAll(existingAssignments);
        
        // Create new assignment
        LeadAssignment assignment = LeadAssignment.builder()
                .lead(lead)
                .agent(agent)
                .assignedBy(assignedBy)
                .isActive(true)
                .build();
        
        LeadAssignment savedAssignment = assignmentRepository.save(assignment);
        
        // Log activity
        activityLogService.logActivity(
            lead,
            agent,
            ActivityType.NOTE,
            String.format("Lead assigned to agent: %s", agent.getFullName())
        );
        
        log.info("Lead assigned successfully to agent: {}", agent.getFullName());
        return savedAssignment;
    }
    
    /**
     * Get active assignment for a lead
     */
    @Transactional(readOnly = true)
    public List<LeadAssignment> getActiveAssignments(Lead lead) {
        return assignmentRepository.findByLeadAndIsActiveTrue(lead);
    }
    
    /**
     * Unassign a lead from an agent
     */
    public void unassignLead(Lead lead, UUID agentId) {
        log.info("Unassigning lead {} from agent {}", lead.getId(), agentId);
        
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", agentId));
        
        assignmentRepository.findByLeadAndAgentAndIsActiveTrue(lead, agent)
                .ifPresent(assignment -> {
                    assignment.setIsActive(false);
                    assignmentRepository.save(assignment);
                    
                    // Log activity
                    activityLogService.logActivity(
                        lead,
                        agent,
                        ActivityType.NOTE,
                        String.format("Lead unassigned from agent: %s", agent.getFullName())
                    );
                });
        
        log.info("Lead unassigned successfully");
    }
}

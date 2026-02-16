package com.insurance.platform.service;

import com.insurance.platform.dto.LeadCreateDTO;
import com.insurance.platform.dto.LeadDTO;
import com.insurance.platform.dto.LeadUpdateDTO;
import com.insurance.platform.entity.Lead;
import com.insurance.platform.entity.LeadActivityLog;
import com.insurance.platform.entity.User;
import com.insurance.platform.enums.ActivityType;
import com.insurance.platform.enums.LeadStatus;
import com.insurance.platform.exception.ResourceNotFoundException;
import com.insurance.platform.mapper.LeadMapper;
import com.insurance.platform.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing leads
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeadService {
    
    private final LeadRepository leadRepository;
    private final LeadMapper leadMapper;
    private final ActivityLogService activityLogService;
    
    /**
     * Create a new lead
     */
    public LeadDTO createLead(LeadCreateDTO createDTO) {
        log.info("Creating new lead with email: {}", createDTO.getEmail());
        
        Lead lead = leadMapper.toEntity(createDTO);
        Lead savedLead = leadRepository.save(lead);
        
        // Log activity
        activityLogService.logActivity(
            savedLead,
            null,
            ActivityType.NOTE,
            "Lead created from " + createDTO.getSource()
        );
        
        log.info("Lead created successfully with ID: {}", savedLead.getId());
        return leadMapper.toDTO(savedLead);
    }
    
    /**
     * Get lead by ID
     */
    @Transactional(readOnly = true)
    public LeadDTO getLeadById(UUID id) {
        log.debug("Fetching lead with ID: {}", id);
        Lead lead = findLeadOrThrow(id);
        return leadMapper.toDTO(lead);
    }
    
    /**
     * Get all leads with pagination
     */
    @Transactional(readOnly = true)
    public Page<LeadDTO> getAllLeads(Pageable pageable) {
        log.debug("Fetching all leads with pagination: {}", pageable);
        return leadRepository.findAll(pageable)
                .map(leadMapper::toDTO);
    }
    
    /**
     * Get leads by status
     */
    @Transactional(readOnly = true)
    public Page<LeadDTO> getLeadsByStatus(LeadStatus status, Pageable pageable) {
        log.debug("Fetching leads with status: {}", status);
        return leadRepository.findByStatus(status, pageable)
                .map(leadMapper::toDTO);
    }
    
    /**
     * Search leads by keyword
     */
    @Transactional(readOnly = true)
    public Page<LeadDTO> searchLeads(String keyword, Pageable pageable) {
        log.debug("Searching leads with keyword: {}", keyword);
        return leadRepository.searchLeads(keyword, pageable)
                .map(leadMapper::toDTO);
    }
    
    /**
     * Update an existing lead
     */
    public LeadDTO updateLead(UUID id, LeadUpdateDTO updateDTO) {
        log.info("Updating lead with ID: {}", id);
        
        Lead lead = findLeadOrThrow(id);
        leadMapper.updateEntityFromDTO(updateDTO, lead);
        Lead updatedLead = leadRepository.save(lead);
        
        // Log activity
        activityLogService.logActivity(
            updatedLead,
            null,
            ActivityType.NOTE,
            "Lead information updated"
        );
        
        log.info("Lead updated successfully: {}", id);
        return leadMapper.toDTO(updatedLead);
    }
    
    /**
     * Update lead status
     */
    public LeadDTO updateLeadStatus(UUID id, LeadStatus newStatus) {
        log.info("Updating lead {} status to {}", id, newStatus);
        
        Lead lead = findLeadOrThrow(id);
        LeadStatus oldStatus = lead.getStatus();
        
        // Validate status transition
        validateStatusTransition(oldStatus, newStatus);
        
        lead.setStatus(newStatus);
        Lead updatedLead = leadRepository.save(lead);
        
        // Log activity
        activityLogService.logActivity(
            updatedLead,
            null,
            ActivityType.STATUS_CHANGE,
            String.format("Status changed from %s to %s", oldStatus, newStatus)
        );
        
        log.info("Lead status updated successfully: {} -> {}", oldStatus, newStatus);
        return leadMapper.toDTO(updatedLead);
    }
    
    /**
     * Soft delete a lead by setting status to REJECTED
     */
    public void deleteLead(UUID id) {
        log.info("Soft deleting lead: {}", id);
        
        Lead lead = findLeadOrThrow(id);
        lead.setStatus(LeadStatus.REJECTED);
        leadRepository.save(lead);
        
        // Log activity
        activityLogService.logActivity(
            lead,
            null,
            ActivityType.NOTE,
            "Lead marked as rejected (soft deleted)"
        );
        
        log.info("Lead soft deleted successfully: {}", id);
    }
    
    /**
     * Get lead entity by ID (internal use)
     */
    public Lead findLeadOrThrow(UUID id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
    }
    
    /**
     * Validate status transitions
     */
    private void validateStatusTransition(LeadStatus from, LeadStatus to) {
        // Define valid transitions
        // NEW -> CONTACTED, INTERESTED, NOT_INTERESTED, REJECTED
        // CONTACTED -> INTERESTED, QUALIFIED, NOT_INTERESTED, REJECTED
        // INTERESTED -> QUALIFIED, PROPOSAL_SENT, NOT_INTERESTED, REJECTED
        // QUALIFIED -> PROPOSAL_SENT, CONVERTED, NOT_INTERESTED, REJECTED
        // PROPOSAL_SENT -> CONVERTED, REJECTED, INTERESTED
        // Terminal states: CONVERTED, REJECTED, NOT_INTERESTED
        
        if (from == to) {
            return; // No change
        }
        
        // Terminal states cannot be changed
        if (from == LeadStatus.CONVERTED || from == LeadStatus.REJECTED) {
            throw new RuntimeException(
                String.format("Cannot change status from terminal state %s", from)
            );
        }
        
        // Add more specific validation rules as needed
        log.debug("Status transition validated: {} -> {}", from, to);
    }
}

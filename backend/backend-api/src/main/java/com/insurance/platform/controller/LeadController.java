package com.insurance.platform.controller;

import com.insurance.platform.dto.ApiResponse;
import com.insurance.platform.dto.LeadCreateDTO;
import com.insurance.platform.dto.LeadDTO;
import com.insurance.platform.dto.LeadUpdateDTO;
import com.insurance.platform.entity.Lead;
import com.insurance.platform.entity.LeadActivityLog;
import com.insurance.platform.enums.LeadStatus;
import com.insurance.platform.service.ActivityLogService;
import com.insurance.platform.service.LeadAssignmentService;
import com.insurance.platform.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Lead Management
 */
@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Lead Management", description = "APIs for managing leads and prospects")
public class LeadController {
    
    private final LeadService leadService;
    private final LeadAssignmentService assignmentService;
    private final ActivityLogService activityLogService;
    
    @PostMapping
    @Operation(summary = "Create a new lead", description = "Creates a new lead in the system")
    public ResponseEntity<ApiResponse<LeadDTO>> createLead(
            @Valid @RequestBody LeadCreateDTO createDTO
    ) {
        log.info("REST: Creating new lead with email: {}", createDTO.getEmail());
        LeadDTO lead = leadService.createLead(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Lead created successfully", lead));
    }
    
    @GetMapping
    @Operation(summary = "Get all leads", description = "Retrieves all leads with pagination")
    public ResponseEntity<ApiResponse<Page<LeadDTO>>> getAllLeads(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) 
            Pageable pageable
    ) {
        log.info("REST: Fetching all leads with pagination");
        Page<LeadDTO> leads = leadService.getAllLeads(pageable);
        return ResponseEntity.ok(ApiResponse.success(leads));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get lead by ID", description = "Retrieves a specific lead by ID")
    public ResponseEntity<ApiResponse<LeadDTO>> getLeadById(
            @Parameter(description = "Lead ID") @PathVariable UUID id
    ) {
        log.info("REST: Fetching lead with ID: {}", id);
        LeadDTO lead = leadService.getLeadById(id);
        return ResponseEntity.ok(ApiResponse.success(lead));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update lead", description = "Updates an existing lead")
    public ResponseEntity<ApiResponse<LeadDTO>> updateLead(
            @Parameter(description = "Lead ID") @PathVariable UUID id,
            @Valid @RequestBody LeadUpdateDTO updateDTO
    ) {
        log.info("REST: Updating lead with ID: {}", id);
        LeadDTO lead = leadService.updateLead(id, updateDTO);
        return ResponseEntity.ok(ApiResponse.success("Lead updated successfully", lead));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete lead", description = "Soft deletes a lead by marking it as rejected")
    public ResponseEntity<ApiResponse<Void>> deleteLead(
            @Parameter(description = "Lead ID") @PathVariable UUID id
    ) {
        log.info("REST: Deleting lead with ID: {}", id);
        leadService.deleteLead(id);
        return ResponseEntity.ok(ApiResponse.success("Lead deleted successfully", null));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search leads", description = "Searches leads by keyword in name, email, or phone")
    public ResponseEntity<ApiResponse<Page<LeadDTO>>> searchLeads(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("REST: Searching leads with keyword: {}", keyword);
        Page<LeadDTO> leads = leadService.searchLeads(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(leads));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get leads by status", description = "Retrieves leads filtered by status")
    public ResponseEntity<ApiResponse<Page<LeadDTO>>> getLeadsByStatus(
            @Parameter(description = "Lead status") @PathVariable LeadStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("REST: Fetching leads with status: {}", status);
        Page<LeadDTO> leads = leadService.getLeadsByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(leads));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Update lead status", description = "Updates the status of a lead")
    public ResponseEntity<ApiResponse<LeadDTO>> updateLeadStatus(
            @Parameter(description = "Lead ID") @PathVariable UUID id,
            @Parameter(description = "New status") @RequestParam LeadStatus status
    ) {
        log.info("REST: Updating status for lead {} to {}", id, status);
        LeadDTO lead = leadService.updateLeadStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Lead status updated successfully", lead));
    }
    
    @PostMapping("/{id}/assign")
    @Operation(summary = "Assign lead to agent", description = "Assigns a lead to a specific agent")
    public ResponseEntity<ApiResponse<Void>> assignLeadToAgent(
            @Parameter(description = "Lead ID") @PathVariable UUID id,
            @Parameter(description = "Agent ID") @RequestParam UUID agentId
    ) {
        log.info("REST: Assigning lead {} to agent {}", id, agentId);
        Lead lead = leadService.findLeadOrThrow(id);
        assignmentService.assignLeadToAgent(lead, agentId, null);
        return ResponseEntity.ok(ApiResponse.success("Lead assigned successfully", null));
    }
    
    @GetMapping("/{id}/activities")
    @Operation(summary = "Get lead activities", description = "Retrieves all activities for a lead")
    public ResponseEntity<ApiResponse<List<LeadActivityLog>>> getLeadActivities(
            @Parameter(description = "Lead ID") @PathVariable UUID id
    ) {
        log.info("REST: Fetching activities for lead: {}", id);
        List<LeadActivityLog> activities = activityLogService.getLeadActivities(id);
        return ResponseEntity.ok(ApiResponse.success(activities));
    }
}

package com.insurance.platform.service;

import com.insurance.platform.entity.Lead;
import com.insurance.platform.entity.LeadActivityLog;
import com.insurance.platform.entity.User;
import com.insurance.platform.enums.ActivityType;
import com.insurance.platform.repository.LeadActivityLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing lead activity logs
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ActivityLogService {
    
    private final LeadActivityLogRepository activityLogRepository;
    
    /**
     * Log an activity on a lead
     */
    public LeadActivityLog logActivity(
            Lead lead,
            User agent,
            ActivityType activityType,
            String description
    ) {
        return logActivity(lead, agent, activityType, description, null);
    }
    
    /**
     * Log an activity with metadata
     */
    public LeadActivityLog logActivity(
            Lead lead,
            User agent,
            ActivityType activityType,
            String description,
            Map<String, Object> metadata
    ) {
        log.debug("Logging {} activity for lead: {}", activityType, lead.getId());
        
        LeadActivityLog activity = LeadActivityLog.builder()
                .lead(lead)
                .agent(agent)
                .activityType(activityType)
                .description(description)
                .metadata(metadata)
                .build();
        
        return activityLogRepository.save(activity);
    }
    
    /**
     * Get all activities for a lead
     */
    @Transactional(readOnly = true)
    public List<LeadActivityLog> getLeadActivities(UUID leadId) {
        log.debug("Fetching activities for lead: {}", leadId);
        return activityLogRepository.findRecentActivitiesByLead(leadId);
    }
    
    /**
     * Get activities with pagination
     */
    @Transactional(readOnly = true)
    public Page<LeadActivityLog> getLeadActivities(Lead lead, Pageable pageable) {
        log.debug("Fetching activities for lead with pagination: {}", lead.getId());
        return activityLogRepository.findByLead(lead, pageable);
    }
}

package com.insurance.platform.repository;

import com.insurance.platform.entity.*;
import com.insurance.platform.enums.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
    List<User> findByStatus(UserStatus status);
    List<User> findByRoleAndStatus(UserRole role, UserStatus status);
    boolean existsByEmail(String email);
}

/**
 * Repository for Lead entity
 */
@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID> {
    Page<Lead> findByStatus(LeadStatus status, Pageable pageable);
    Page<Lead> findBySource(LeadSource source, Pageable pageable);
    List<Lead> findByStatusIn(List<LeadStatus> statuses);
    
    @Query("SELECT l FROM Lead l WHERE " +
           "LOWER(l.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Lead> searchLeads(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT l FROM Lead l WHERE l.status = :status AND l.createdAt >= :startDate")
    List<Lead> findRecentLeadsByStatus(@Param("status") LeadStatus status, @Param("startDate") OffsetDateTime startDate);
}

/**
 * Repository for ProductCategory entity
 */
@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, UUID> {
    List<ProductCategory> findByIsActiveTrue();
    Optional<ProductCategory> findByName(String name);
    List<ProductCategory> findByParentCategoryIsNull();
    List<ProductCategory> findByParentCategory(ProductCategory parent);
}

/**
 * Repository for Product entity
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    Page<Product> findByIsActiveTrue(Pageable pageable);
    Page<Product> findByCategory(ProductCategory category, Pageable pageable);
    Page<Product> findByIsFeaturedTrue(Pageable pageable);
    List<Product> findByCategoryAndIsActiveTrue(ProductCategory category);
    
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchProducts(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Vector similarity search for RAG-based recommendations
     * Returns products similar to the query embedding
     */
    @Query(value = "SELECT p.*, 1 - (p.embedding <=> CAST(:queryEmbedding AS vector)) AS similarity " +
                   "FROM products p " +
                   "WHERE p.is_active = true " +
                   "ORDER BY p.embedding <=> CAST(:queryEmbedding AS vector) " +
                   "LIMIT :limit", 
           nativeQuery = true)
    List<Product> findSimilarProducts(@Param("queryEmbedding") String queryEmbedding, @Param("limit") int limit);
}

/**
 * Repository for LeadAssignment entity
 */
@Repository
public interface LeadAssignmentRepository extends JpaRepository<LeadAssignment, UUID> {
    List<LeadAssignment> findByLeadAndIsActiveTrue(Lead lead);
    List<LeadAssignment> findByAgentAndIsActiveTrue(User agent);
    Optional<LeadAssignment> findByLeadAndAgentAndIsActiveTrue(Lead lead, User agent);
    
    @Query("SELECT la FROM LeadAssignment la WHERE la.agent.id = :agentId AND la.isActive = true")
    Page<LeadAssignment> findActiveAssignmentsByAgent(@Param("agentId") UUID agentId, Pageable pageable);
}

/**
 * Repository for LeadActivityLog entity
 */
@Repository
public interface LeadActivityLogRepository extends JpaRepository<LeadActivityLog, UUID> {
    List<LeadActivityLog> findByLeadOrderByCreatedAtDesc(Lead lead);
    List<LeadActivityLog> findByLeadAndActivityType(Lead lead, ActivityType activityType);
    Page<LeadActivityLog> findByLead(Lead lead, Pageable pageable);
    
    @Query("SELECT la FROM LeadActivityLog la WHERE la.lead.id = :leadId ORDER BY la.createdAt DESC")
    List<LeadActivityLog> findRecentActivitiesByLead(@Param("leadId") UUID leadId);
}

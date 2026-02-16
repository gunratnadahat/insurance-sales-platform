package com.insurance.platform.service;

import com.insurance.platform.dto.ProductCategoryDTO;
import com.insurance.platform.entity.ProductCategory;
import com.insurance.platform.exception.ResourceNotFoundException;
import com.insurance.platform.mapper.ProductCategoryMapper;
import com.insurance.platform.repository.ProductCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing product categories
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductCategoryService {
    
    private final ProductCategoryRepository categoryRepository;
    private final ProductCategoryMapper categoryMapper;
    
    /**
     * Create a new category
     */
    public ProductCategoryDTO createCategory(ProductCategoryDTO dto) {
        log.info("Creating new category: {}", dto.getName());
        
        ProductCategory category = categoryMapper.toEntity(dto);
        
        // Set parent category if provided
        if (dto.getParentCategoryId() != null) {
            ProductCategory parent = categoryRepository.findById(dto.getParentCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", "id", dto.getParentCategoryId()));
            category.setParentCategory(parent);
        }
        
        ProductCategory savedCategory = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", savedCategory.getId());
        
        return categoryMapper.toDTO(savedCategory);
    }
    
    /**
     * Get category by ID
     */
    @Transactional(readOnly = true)
    public ProductCategoryDTO getCategoryById(UUID id) {
        log.debug("Fetching category with ID: {}", id);
        ProductCategory category = findCategoryOrThrow(id);
        return categoryMapper.toDTO(category);
    }
    
    /**
     * Get all categories
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryDTO> getAllCategories() {
        log.debug("Fetching all categories");
        List<ProductCategory> categories = categoryRepository.findAll();
        return categoryMapper.toDTOList(categories);
    }
    
    /**
     * Get active categories
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryDTO> getActiveCategories() {
        log.debug("Fetching active categories");
        List<ProductCategory> categories = categoryRepository.findByIsActiveTrue();
        return categoryMapper.toDTOList(categories);
    }
    
    /**
     * Get root categories (no parent)
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryDTO> getRootCategories() {
        log.debug("Fetching root categories");
        List<ProductCategory> categories = categoryRepository.findByParentCategoryIsNull();
        return categoryMapper.toDTOList(categories);
    }
    
    /**
     * Get subcategories of a category
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryDTO> getSubcategories(UUID parentId) {
        log.debug("Fetching subcategories for parent: {}", parentId);
        ProductCategory parent = findCategoryOrThrow(parentId);
        List<ProductCategory> subcategories = categoryRepository.findByParentCategory(parent);
        return categoryMapper.toDTOList(subcategories);
    }
    
    /**
     * Update a category
     */
    public ProductCategoryDTO updateCategory(UUID id, ProductCategoryDTO dto) {
        log.info("Updating category with ID: {}", id);
        
        ProductCategory category = findCategoryOrThrow(id);
        
        // Update fields
        if (dto.getName() != null) {
            category.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            category.setDescription(dto.getDescription());
        }
        if (dto.getIconUrl() != null) {
            category.setIconUrl(dto.getIconUrl());
        }
        if (dto.getDisplayOrder() != null) {
            category.setDisplayOrder(dto.getDisplayOrder());
        }
        if (dto.getIsActive() != null) {
            category.setIsActive(dto.getIsActive());
        }
        
        ProductCategory updatedCategory = categoryRepository.save(category);
        log.info("Category updated successfully: {}", id);
        
        return categoryMapper.toDTO(updatedCategory);
    }
    
    /**
     * Delete a category
     */
    public void deleteCategory(UUID id) {
        log.info("Deleting category: {}", id);
        
        ProductCategory category = findCategoryOrThrow(id);
        
        // Check if category has products
        // In a real application, you might want to prevent deletion or handle cascading
        
        categoryRepository.delete(category);
        log.info("Category deleted successfully: {}", id);
    }
    
    /**
     * Find category by ID or throw exception
     */
    private ProductCategory findCategoryOrThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", "id", id));
    }
}

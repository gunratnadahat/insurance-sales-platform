package com.insurance.platform.service;

import com.insurance.platform.dto.ProductCreateDTO;
import com.insurance.platform.dto.ProductDTO;
import com.insurance.platform.dto.ProductUpdateDTO;
import com.insurance.platform.entity.Product;
import com.insurance.platform.entity.ProductCategory;
import com.insurance.platform.exception.ResourceNotFoundException;
import com.insurance.platform.mapper.ProductMapper;
import com.insurance.platform.repository.ProductCategoryRepository;
import com.insurance.platform.repository.ProductRepository;
import com.pgvector.PGvector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing products
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final EmbeddingService embeddingService;
    
    /**
     * Create a new product with automatic embedding generation
     */
    public ProductDTO createProduct(ProductCreateDTO createDTO) {
        log.info("Creating new product: {}", createDTO.getName());
        
        // Find category
        ProductCategory category = categoryRepository.findById(createDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", "id", createDTO.getCategoryId()));
        
        // Convert DTO to entity
        Product product = productMapper.toEntity(createDTO);
        product.setCategory(category);
        
        // Generate embedding
        try {
            PGvector embedding = embeddingService.generateProductEmbedding(
                    product.getName(),
                    product.getDescription()
            );
            product.setEmbedding(embedding);
            log.debug("Generated embedding for product: {}", product.getName());
        } catch (Exception e) {
            log.error("Failed to generate embedding for product: {}", e.getMessage());
            // Continue without embedding - can be regenerated later
        }
        
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        
        return productMapper.toDTO(savedProduct);
    }
    
    /**
     * Get product by ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(UUID id) {
        log.debug("Fetching product with ID: {}", id);
        Product product = findProductOrThrow(id);
        return productMapper.toDTO(product);
    }
    
    /**
     * Get all products with pagination
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products with pagination");
        return productRepository.findAll(pageable)
                .map(productMapper::toDTO);
    }
    
    /**
     * Get active products
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getActiveProducts(Pageable pageable) {
        log.debug("Fetching active products");
        return productRepository.findByIsActiveTrue(pageable)
                .map(productMapper::toDTO);
    }
    
    /**
     * Get products by category
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByCategory(UUID categoryId, Pageable pageable) {
        log.debug("Fetching products for category: {}", categoryId);
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductCategory", "id", categoryId));
        
        return productRepository.findByCategory(category, pageable)
                .map(productMapper::toDTO);
    }
    
    /**
     * Search products by keyword
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchProducts(keyword, pageable)
                .map(productMapper::toDTO);
    }
    
    /**
     * Update an existing product
     */
    public ProductDTO updateProduct(UUID id, ProductUpdateDTO updateDTO) {
        log.info("Updating product with ID: {}", id);
        
        Product product = findProductOrThrow(id);
        
        // Store old values to check if embedding needs regeneration
        String oldName = product.getName();
        String oldDescription = product.getDescription();
        
        // Update fields
        productMapper.updateEntityFromDTO(updateDTO, product);
        
        // Regenerate embedding if name or description changed
        boolean contentChanged = 
                (updateDTO.getName() != null && !updateDTO.getName().equals(oldName)) ||
                (updateDTO.getDescription() != null && !updateDTO.getDescription().equals(oldDescription));
        
        if (contentChanged) {
            try {
                PGvector newEmbedding = embeddingService.generateProductEmbedding(
                        product.getName(),
                        product.getDescription()
                );
                product.setEmbedding(newEmbedding);
                log.debug("Regenerated embedding for updated product");
            } catch (Exception e) {
                log.error("Failed to regenerate embedding: {}", e.getMessage());
            }
        }
        
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", id);
        
        return productMapper.toDTO(updatedProduct);
    }
    
    /**
     * Soft delete a product
     */
    public void deleteProduct(UUID id) {
        log.info("Soft deleting product: {}", id);
        
        Product product = findProductOrThrow(id);
        product.setIsActive(false);
        productRepository.save(product);
        
        log.info("Product soft deleted successfully: {}", id);
    }
    
    /**
     * Get product entity by ID (internal use)
     */
    public Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }
    
    /**
     * Regenerate embeddings for all products (batch operation)
     */
    public void regenerateAllEmbeddings() {
        log.info("Starting batch embedding regeneration for all products");
        
        List<Product> products = productRepository.findAll();
        int successCount = 0;
        int failCount = 0;
        
        for (Product product : products) {
            try {
                PGvector embedding = embeddingService.generateProductEmbedding(
                        product.getName(),
                        product.getDescription()
                );
                product.setEmbedding(embedding);
                productRepository.save(product);
                successCount++;
                
                if (successCount % 10 == 0) {
                    log.info("Regenerated embeddings for {} products", successCount);
                }
            } catch (Exception e) {
                log.error("Failed to regenerate embedding for product {}: {}", 
                         product.getId(), e.getMessage());
                failCount++;
            }
        }
        
        log.info("Batch embedding regeneration complete. Success: {}, Failed: {}", 
                successCount, failCount);
    }
}

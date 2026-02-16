package com.insurance.platform.service;

import com.insurance.platform.dto.ProductDTO;
import com.insurance.platform.dto.RecommendationRequestDTO;
import com.insurance.platform.entity.Product;
import com.insurance.platform.mapper.ProductMapper;
import com.insurance.platform.repository.ProductRepository;
import com.pgvector.PGvector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for vector similarity search and RAG-based recommendations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class VectorSearchService {
    
    private final ProductRepository productRepository;
    private final EmbeddingService embeddingService;
    private final ProductMapper productMapper;
    
    @Value("${app.vector-search.similarity-threshold:0.7}")
    private double similarityThreshold;
    
    @Value("${app.vector-search.max-results:5}")
    private int defaultMaxResults;
    
    /**
     * Find similar products based on a product ID
     */
    public List<ProductDTO> findSimilarProducts(Product product, int limit) {
        log.info("Finding similar products for: {}", product.getName());
        
        if (product.getEmbedding() == null) {
            log.warn("Product has no embedding, cannot find similar products");
            return List.of();
        }
        
        String embeddingString = embeddingService.vectorToString(product.getEmbedding());
        List<Product> similarProducts = productRepository.findSimilarProducts(embeddingString, limit + 1);
        
        // Filter out the original product and convert to DTOs
        return similarProducts.stream()
                .filter(p -> !p.getId().equals(product.getId()))
                .limit(limit)
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get product recommendations based on user needs
     */
    public List<ProductDTO> getRecommendations(RecommendationRequestDTO request) {
        log.info("Getting recommendations for needs: {}", request.getNeedsDescription());
        
        // Generate embedding for the needs description
        PGvector queryEmbedding = embeddingService.generateQueryEmbedding(request.getNeedsDescription());
        
        if (queryEmbedding == null) {
            log.error("Failed to generate query embedding");
            return List.of();
        }
        
        int limit = request.getMaxResults() != null ? request.getMaxResults() : defaultMaxResults;
        String embeddingString = embeddingService.vectorToString(queryEmbedding);
        
        // Get similar products
        List<Product> products = productRepository.findSimilarProducts(embeddingString, limit * 2);
        
        // Apply additional filters based on request criteria
        return products.stream()
                .filter(product -> matchesCriteria(product, request))
                .limit(limit)
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Search products by keyword with semantic similarity
     */
    public List<ProductDTO> searchWithSemantics(String keyword, int limit) {
        log.info("Semantic search for keyword: {}", keyword);
        
        // Generate embedding for keyword
        PGvector queryEmbedding = embeddingService.generateQueryEmbedding(keyword);
        
        if (queryEmbedding == null) {
            log.error("Failed to generate query embedding for keyword search");
            return List.of();
        }
        
        String embeddingString = embeddingService.vectorToString(queryEmbedding);
        List<Product> products = productRepository.findSimilarProducts(embeddingString, limit);
        
        return products.stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Check if product matches the request criteria
     */
    private boolean matchesCriteria(Product product, RecommendationRequestDTO request) {
        // Age eligibility
        if (request.getAge() != null) {
            if (product.getMinAge() != null && request.getAge() < product.getMinAge()) {
                return false;
            }
            if (product.getMaxAge() != null && request.getAge() > product.getMaxAge()) {
                return false;
            }
        }
        
        // Budget constraints
        if (request.getBudgetMax() != null && product.getMinPremium() != null) {
            if (product.getMinPremium().compareTo(request.getBudgetMax()) > 0) {
                return false;
            }
        }
        
        // Coverage requirements
        if (request.getDesiredCoverage() != null && product.getMaxCoverage() != null) {
            if (request.getDesiredCoverage().compareTo(product.getMaxCoverage()) > 0) {
                return false;
            }
        }
        
        // Policy term
        if (request.getPolicyTermYears() != null) {
            if (product.getPolicyTermMax() != null && request.getPolicyTermYears() > product.getPolicyTermMax()) {
                return false;
            }
            if (product.getPolicyTermMin() != null && request.getPolicyTermYears() < product.getPolicyTermMin()) {
                return false;
            }
        }
        
        return true;
    }
}

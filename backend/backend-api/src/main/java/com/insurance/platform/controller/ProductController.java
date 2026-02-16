package com.insurance.platform.controller;

import com.insurance.platform.dto.ApiResponse;
import com.insurance.platform.dto.ProductCreateDTO;
import com.insurance.platform.dto.ProductDTO;
import com.insurance.platform.dto.ProductUpdateDTO;
import com.insurance.platform.dto.RecommendationRequestDTO;
import com.insurance.platform.entity.Product;
import com.insurance.platform.service.ProductService;
import com.insurance.platform.service.VectorSearchService;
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
 * REST Controller for Product Management
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing insurance products")
public class ProductController {
    
    private final ProductService productService;
    private final VectorSearchService vectorSearchService;
    
    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new insurance product with automatic embedding generation")
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(
            @Valid @RequestBody ProductCreateDTO createDTO
    ) {
        log.info("REST: Creating new product: {}", createDTO.getName());
        ProductDTO product = productService.createProduct(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }
    
    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all products with pagination")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getAllProducts(
            @RequestParam(required = false, defaultValue = "true") Boolean activeOnly,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) 
            Pageable pageable
    ) {
        log.info("REST: Fetching all products (activeOnly: {})", activeOnly);
        Page<ProductDTO> products = activeOnly 
                ? productService.getActiveProducts(pageable)
                : productService.getAllProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success(products));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by ID")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(
            @Parameter(description = "Product ID") @PathVariable UUID id
    ) {
        log.info("REST: Fetching product with ID: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates an existing product and regenerates embedding if needed")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @Parameter(description = "Product ID") @PathVariable UUID id,
            @Valid @RequestBody ProductUpdateDTO updateDTO
    ) {
        log.info("REST: Updating product with ID: {}", id);
        ProductDTO product = productService.updateProduct(id, updateDTO);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", product));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Soft deletes a product by marking it as inactive")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @Parameter(description = "Product ID") @PathVariable UUID id
    ) {
        log.info("REST: Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Searches products by keyword in name or description")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> searchProducts(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("REST: Searching products with keyword: {}", keyword);
        Page<ProductDTO> products = productService.searchProducts(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(products));
    }
    
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieves products filtered by category")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getProductsByCategory(
            @Parameter(description = "Category ID") @PathVariable UUID categoryId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("REST: Fetching products for category: {}", categoryId);
        Page<ProductDTO> products = productService.getProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success(products));
    }
    
    @GetMapping("/similar/{id}")
    @Operation(summary = "Find similar products", description = "Finds products similar to the given product using vector similarity search")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> findSimilarProducts(
            @Parameter(description = "Product ID") @PathVariable UUID id,
            @Parameter(description = "Maximum number of results") @RequestParam(defaultValue = "5") int limit
    ) {
        log.info("REST: Finding similar products for ID: {}", id);
        Product product = productService.findProductOrThrow(id);
        List<ProductDTO> similarProducts = vectorSearchService.findSimilarProducts(product, limit);
        return ResponseEntity.ok(ApiResponse.success(similarProducts));
    }
    
    @PostMapping("/recommend")
    @Operation(summary = "Get AI recommendations", description = "Gets product recommendations based on user needs using RAG")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getRecommendations(
            @Valid @RequestBody RecommendationRequestDTO request
    ) {
        log.info("REST: Getting recommendations for needs: {}", request.getNeedsDescription());
        List<ProductDTO> recommendations = vectorSearchService.getRecommendations(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Found " + recommendations.size() + " matching products",
                recommendations
        ));
    }
    
    @PostMapping("/regenerate-embeddings")
    @Operation(summary = "Regenerate all embeddings", description = "Batch regenerates embeddings for all products (admin only)")
    public ResponseEntity<ApiResponse<Void>> regenerateEmbeddings() {
        log.info("REST: Starting batch embedding regeneration");
        productService.regenerateAllEmbeddings();
        return ResponseEntity.ok(ApiResponse.success("Embedding regeneration started", null));
    }
}

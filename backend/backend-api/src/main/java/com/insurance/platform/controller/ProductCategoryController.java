package com.insurance.platform.controller;

import com.insurance.platform.dto.ApiResponse;
import com.insurance.platform.dto.ProductCategoryDTO;
import com.insurance.platform.service.ProductCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Product Category Management
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Category Management", description = "APIs for managing product categories")
public class ProductCategoryController {
    
    private final ProductCategoryService categoryService;
    
    @PostMapping
    @Operation(summary = "Create a new category", description = "Creates a new product category")
    public ResponseEntity<ApiResponse<ProductCategoryDTO>> createCategory(
            @Valid @RequestBody ProductCategoryDTO dto
    ) {
        log.info("REST: Creating new category: {}", dto.getName());
        ProductCategoryDTO category = categoryService.createCategory(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", category));
    }
    
    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieves all product categories")
    public ResponseEntity<ApiResponse<List<ProductCategoryDTO>>> getAllCategories(
            @RequestParam(required = false, defaultValue = "false") Boolean activeOnly
    ) {
        log.info("REST: Fetching all categories (activeOnly: {})", activeOnly);
        List<ProductCategoryDTO> categories = activeOnly
                ? categoryService.getActiveCategories()
                : categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieves a specific category by ID")
    public ResponseEntity<ApiResponse<ProductCategoryDTO>> getCategoryById(
            @Parameter(description = "Category ID") @PathVariable UUID id
    ) {
        log.info("REST: Fetching category with ID: {}", id);
        ProductCategoryDTO category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(category));
    }
    
    @GetMapping("/root")
    @Operation(summary = "Get root categories", description = "Retrieves top-level categories (no parent)")
    public ResponseEntity<ApiResponse<List<ProductCategoryDTO>>> getRootCategories() {
        log.info("REST: Fetching root categories");
        List<ProductCategoryDTO> categories = categoryService.getRootCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @GetMapping("/{id}/subcategories")
    @Operation(summary = "Get subcategories", description = "Retrieves subcategories of a parent category")
    public ResponseEntity<ApiResponse<List<ProductCategoryDTO>>> getSubcategories(
            @Parameter(description = "Parent category ID") @PathVariable UUID id
    ) {
        log.info("REST: Fetching subcategories for parent: {}", id);
        List<ProductCategoryDTO> subcategories = categoryService.getSubcategories(id);
        return ResponseEntity.ok(ApiResponse.success(subcategories));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Updates an existing category")
    public ResponseEntity<ApiResponse<ProductCategoryDTO>> updateCategory(
            @Parameter(description = "Category ID") @PathVariable UUID id,
            @Valid @RequestBody ProductCategoryDTO dto
    ) {
        log.info("REST: Updating category with ID: {}", id);
        ProductCategoryDTO category = categoryService.updateCategory(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", category));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Deletes a category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @Parameter(description = "Category ID") @PathVariable UUID id
    ) {
        log.info("REST: Deleting category with ID: {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }
}

package com.insurance.platform.mapper;

import com.insurance.platform.dto.ProductCreateDTO;
import com.insurance.platform.dto.ProductDTO;
import com.insurance.platform.dto.ProductUpdateDTO;
import com.insurance.platform.entity.Product;
import org.mapstruct.*;

import java.util.Arrays;
import java.util.List;

/**
 * MapStruct mapper for Product entity and DTOs
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ProductMapper {
    
    /**
     * Convert Product entity to ProductDTO
     */
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "keyBenefits", expression = "java(arrayToList(product.getKeyBenefits()))")
    @Mapping(target = "exclusions", expression = "java(arrayToList(product.getExclusions()))")
    @Mapping(target = "tags", expression = "java(arrayToList(product.getTags()))")
    @Mapping(target = "similarityScore", ignore = true)
    ProductDTO toDTO(Product product);
    
    /**
     * Convert list of Product entities to list of ProductDTOs
     */
    List<ProductDTO> toDTOList(List<Product> products);
    
    /**
     * Convert ProductCreateDTO to Product entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "embedding", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "keyBenefits", expression = "java(listToArray(createDTO.getKeyBenefits()))")
    @Mapping(target = "exclusions", expression = "java(listToArray(createDTO.getExclusions()))")
    @Mapping(target = "tags", expression = "java(listToArray(createDTO.getTags()))")
    Product toEntity(ProductCreateDTO createDTO);
    
    /**
     * Update Product entity from ProductUpdateDTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "embedding", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "keyBenefits", expression = "java(listToArray(updateDTO.getKeyBenefits()))")
    @Mapping(target = "exclusions", expression = "java(listToArray(updateDTO.getExclusions()))")
    @Mapping(target = "tags", expression = "java(listToArray(updateDTO.getTags()))")
    void updateEntityFromDTO(ProductUpdateDTO updateDTO, @MappingTarget Product product);
    
    // Helper methods for array conversions
    default List<String> arrayToList(String[] array) {
        return array != null ? Arrays.asList(array) : null;
    }
    
    default String[] listToArray(List<String> list) {
        return list != null ? list.toArray(new String[0]) : null;
    }
}

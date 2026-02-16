package com.insurance.platform.mapper;

import com.insurance.platform.dto.ProductCategoryDTO;
import com.insurance.platform.entity.ProductCategory;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for ProductCategory entity and DTOs
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ProductCategoryMapper {
    
    @Mapping(target = "parentCategoryId", source = "parentCategory.id")
    ProductCategoryDTO toDTO(ProductCategory category);
    
    List<ProductCategoryDTO> toDTOList(List<ProductCategory> categories);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parentCategory", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProductCategory toEntity(ProductCategoryDTO dto);
}

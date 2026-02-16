package com.insurance.platform.mapper;

import com.insurance.platform.dto.LeadCreateDTO;
import com.insurance.platform.dto.LeadDTO;
import com.insurance.platform.dto.LeadUpdateDTO;
import com.insurance.platform.entity.Lead;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Lead entity and DTOs
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface LeadMapper {
    
    /**
     * Convert Lead entity to LeadDTO
     */
    @Mapping(target = "fullName", expression = "java(lead.getFullName())")
    LeadDTO toDTO(Lead lead);
    
    /**
     * Convert list of Lead entities to list of LeadDTOs
     */
    List<LeadDTO> toDTOList(List<Lead> leads);
    
    /**
     * Convert LeadCreateDTO to Lead entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "NEW")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Lead toEntity(LeadCreateDTO createDTO);
    
    /**
     * Update Lead entity from LeadUpdateDTO
     * Only updates non-null fields
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDTO(LeadUpdateDTO updateDTO, @MappingTarget Lead lead);
}

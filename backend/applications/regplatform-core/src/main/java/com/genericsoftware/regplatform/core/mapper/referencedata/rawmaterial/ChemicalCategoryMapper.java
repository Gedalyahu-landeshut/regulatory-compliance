package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ChemicalCategoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateChemicalCategoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateChemicalCategoryRequest;

import java.util.List;

/**
 * Static utility mapper for ChemicalCategory entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.1.1
 */
public final class ChemicalCategoryMapper {

    private ChemicalCategoryMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateChemicalCategoryRequest to a ChemicalCategory entity.
     *
     * @param request the creation request
     * @return the domain entity
     */
    public static ChemicalCategory toEntity(CreateChemicalCategoryRequest request) {
        return ChemicalCategory.builder().name(request.name()).build();
    }

    /**
     * Converts a ChemicalCategory entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static ChemicalCategoryResponse toResponse(ChemicalCategory entity) {
        return new ChemicalCategoryResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of ChemicalCategory entities to response DTOs.
     *
     * @param entities the list of domain entities
     * @return list of response DTOs
     */
    public static List<ChemicalCategoryResponse> toResponseList(List<ChemicalCategory> entities) {
        return entities.stream().map(ChemicalCategoryMapper::toResponse).toList();
    }

    /**
     * Updates an existing ChemicalCategory entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(ChemicalCategory entity, UpdateChemicalCategoryRequest request) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}

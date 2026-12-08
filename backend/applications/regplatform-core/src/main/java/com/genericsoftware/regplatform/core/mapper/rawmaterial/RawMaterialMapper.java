package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRequest;

import java.util.List;

/**
 * Static mapper utility for converting between RawMaterial entities and DTOs.
 *
 * <p>
 * Provides conversion methods for create, update, and response transformations. All methods are static; instantiation
 * is prevented.
 *
 * @since 1.0
 */
public final class RawMaterialMapper {

    private RawMaterialMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a create request to a RawMaterial entity.
     *
     * @param request the creation request
     * @return the new RawMaterial entity (not yet persisted)
     */
    public static RawMaterial toEntity(CreateRawMaterialRequest request) {
        return RawMaterial.builder().commercialName(request.commercialName()).build();
    }

    /**
     * Converts a RawMaterial entity to a response DTO.
     *
     * @param entity the RawMaterial entity
     * @return the response DTO with all fields
     */
    public static RawMaterialResponse toResponse(RawMaterial entity) {
        return new RawMaterialResponse(entity.getId(), entity.getCommercialName(),
                // Chemical category fields
                entity.getChemicalCategory() != null ? entity.getChemicalCategory().getId() : null,
                entity.getChemicalCategory() != null ? entity.getChemicalCategory().getName() : null,
                entity.getChemicalCategoryComposition(), entity.getDetailsOfOrigins(), entity.getManufacturingProcess(),
                entity.getStartingCompound(),
                // Audit fields
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of RawMaterial entities to a list of response DTOs.
     *
     * @param entities the list of RawMaterial entities
     * @return the list of response DTOs
     */
    public static List<RawMaterialResponse> toResponseList(List<RawMaterial> entities) {
        return entities.stream().map(RawMaterialMapper::toResponse).toList();
    }

    /**
     * Updates an existing RawMaterial entity with values from an update request.
     *
     * <p>
     * Only fields present in the request (Optional.isPresent) are updated; all other fields retain their existing
     * values. Note: chemicalCategoryId is handled in the service layer to resolve the actual ChemicalCategory entity.
     *
     * @param entity the existing RawMaterial entity to update
     * @param request the update request with optional fields
     * @return the updated RawMaterial entity
     */
    public static RawMaterial updateEntity(RawMaterial entity, UpdateRawMaterialRequest request) {
        request.commercialName().ifPresent(entity::setCommercialName);
        request.chemicalCategoryComposition().ifPresent(entity::setChemicalCategoryComposition);
        request.detailsOfOrigins().ifPresent(entity::setDetailsOfOrigins);
        request.manufacturingProcess().ifPresent(entity::setManufacturingProcess);
        request.startingCompound().ifPresent(entity::setStartingCompound);
        return entity;
    }
}

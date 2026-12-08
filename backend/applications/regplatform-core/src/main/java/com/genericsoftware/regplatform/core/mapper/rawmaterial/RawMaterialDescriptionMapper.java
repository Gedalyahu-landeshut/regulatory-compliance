package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDescriptionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDescriptionRequest;

import java.util.List;

/**
 * Mapper for RawMaterialDescription entity and DTOs.
 *
 * <p>
 * Provides static utility methods for converting between entity and DTO representations.
 *
 * @since 1.0
 */
public final class RawMaterialDescriptionMapper {

    private RawMaterialDescriptionMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a create request to an entity.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the entity
     */
    public static RawMaterialDescription toEntity(java.util.UUID rawMaterialId,
            CreateRawMaterialDescriptionRequest request) {
        return RawMaterialDescription.builder().rawMaterialId(rawMaterialId).description(request.description())
                .launchDate(request.launchDate()).build();
    }

    /**
     * Converts an entity to a response.
     *
     * @param entity the entity
     * @return the response
     */
    public static RawMaterialDescriptionResponse toResponse(RawMaterialDescription entity) {
        String productTypeName = entity.getProductType() != null ? entity.getProductType().getName() : null;

        return new RawMaterialDescriptionResponse(entity.getRawMaterialId(), entity.getDescription(),
                entity.getProductType() != null ? entity.getProductType().getId() : null, productTypeName,
                entity.getLaunchDate(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to responses.
     *
     * @param entities the entities
     * @return the responses
     */
    public static List<RawMaterialDescriptionResponse> toResponseList(List<RawMaterialDescription> entities) {
        return entities.stream().map(RawMaterialDescriptionMapper::toResponse).toList();
    }

    /**
     * Updates an entity from a request.
     *
     * <p>
     * Only fields present in the request are updated.
     *
     * @param entity the entity to update
     * @param request the update request
     * @param productType the product type to set (if any)
     * @return the updated entity
     */
    public static RawMaterialDescription updateEntity(RawMaterialDescription entity,
            UpdateRawMaterialDescriptionRequest request, ProductType productType) {
        request.description().ifPresent(entity::setDescription);
        request.launchDate().ifPresent(entity::setLaunchDate);

        if (request.productTypeId().isPresent()) {
            entity.setProductType(productType);
        }

        return entity;
    }
}

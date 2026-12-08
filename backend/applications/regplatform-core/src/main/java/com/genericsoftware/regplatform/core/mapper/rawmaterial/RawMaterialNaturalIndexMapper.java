package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialNaturalIndex;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialNaturalIndexRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialNaturalIndexResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialNaturalIndexRequest;

/**
 * Static utility mapper for RawMaterialNaturalIndex entity and DTOs.
 *
 * <p>
 * Provides conversion methods between entity and data transfer objects with a focus on immutability and functional
 * programming patterns.
 *
 * @since 4.1.1
 */
public final class RawMaterialNaturalIndexMapper {

    private RawMaterialNaturalIndexMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a CreateRawMaterialNaturalIndexRequest to a RawMaterialNaturalIndex entity.
     *
     * @param rawMaterialId the raw material ID (not used in entity creation but included for API consistency)
     * @param request the creation request
     * @return the domain entity
     */
    public static RawMaterialNaturalIndex toEntity(java.util.UUID rawMaterialId,
            CreateRawMaterialNaturalIndexRequest request) {
        return RawMaterialNaturalIndex.builder().isoNaturalContent(request.isoNaturalContent().orElse(null))
                .isoNaturalOriginContent(request.isoNaturalOriginContent().orElse(null))
                .isoOrganicContent(request.isoOrganicContent().orElse(null))
                .isoOrganicOriginContent(request.isoOrganicOriginContent().orElse(null))
                .cosmosSyntheticGraft(request.cosmosSyntheticGraft().orElse(null))
                .cosmosSynthetic(request.cosmosSynthetic().orElse(null)).cosmosPpai(request.cosmosPpai().orElse(null))
                .cosmosCpai(request.cosmosCpai().orElse(null))
                .cosmosOrganicPpai(request.cosmosOrganicPpai().orElse(null))
                .cosmosOrganicCpai(request.cosmosOrganicCpai().orElse(null)).build();
    }

    /**
     * Converts a RawMaterialNaturalIndex entity to a response DTO.
     *
     * @param entity the domain entity
     * @return the response DTO
     */
    public static RawMaterialNaturalIndexResponse toResponse(RawMaterialNaturalIndex entity) {
        return new RawMaterialNaturalIndexResponse(entity.getId(), entity.getRawMaterial().getId(),
                java.util.Optional.ofNullable(entity.getIsoNaturalContent()),
                java.util.Optional.ofNullable(entity.getIsoNaturalOriginContent()),
                java.util.Optional.ofNullable(entity.getIsoOrganicContent()),
                java.util.Optional.ofNullable(entity.getIsoOrganicOriginContent()),
                java.util.Optional.ofNullable(entity.getCosmosSyntheticGraft()),
                java.util.Optional.ofNullable(entity.getCosmosSynthetic()),
                java.util.Optional.ofNullable(entity.getCosmosPpai()),
                java.util.Optional.ofNullable(entity.getCosmosCpai()),
                java.util.Optional.ofNullable(entity.getCosmosOrganicPpai()),
                java.util.Optional.ofNullable(entity.getCosmosOrganicCpai()), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Updates an existing RawMaterialNaturalIndex entity with data from an update request.
     *
     * @param entity the entity to update
     * @param request the update request containing optional fields
     */
    public static void updateEntity(RawMaterialNaturalIndex entity, UpdateRawMaterialNaturalIndexRequest request) {
        request.isoNaturalContent().ifPresent(entity::setIsoNaturalContent);
        request.isoNaturalOriginContent().ifPresent(entity::setIsoNaturalOriginContent);
        request.isoOrganicContent().ifPresent(entity::setIsoOrganicContent);
        request.isoOrganicOriginContent().ifPresent(entity::setIsoOrganicOriginContent);
        request.cosmosSyntheticGraft().ifPresent(entity::setCosmosSyntheticGraft);
        request.cosmosSynthetic().ifPresent(entity::setCosmosSynthetic);
        request.cosmosPpai().ifPresent(entity::setCosmosPpai);
        request.cosmosCpai().ifPresent(entity::setCosmosCpai);
        request.cosmosOrganicPpai().ifPresent(entity::setCosmosOrganicPpai);
        request.cosmosOrganicCpai().ifPresent(entity::setCosmosOrganicCpai);
    }
}

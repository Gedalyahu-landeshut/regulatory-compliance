package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingUpdateRequest;
import java.util.List;
import java.util.UUID;

/**
 * Static utility mapper for {@link RawmaterialSitePackaging}.
 *
 * @since 1.0
 */
public final class PackagingMapper {

    private PackagingMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a {@link PackagingCreateRequest} to a new entity.
     *
     * @param request the create request
     * @param offerId the parent offer identifier
     * @return a new unsaved entity
     */
    public static RawmaterialSitePackaging toEntity(PackagingCreateRequest request, UUID offerId) {
        return RawmaterialSitePackaging.builder().offerId(offerId).packagingTypeId(request.packagingTypeId())
                .packSize(request.packSize()).packSizeUnitId(request.packSizeUnitId()).build();
    }

    /**
     * Applies fields from a {@link PackagingUpdateRequest} onto an existing entity (partial update).
     *
     * @param request the update request
     * @param entity the entity to modify in-place
     */
    public static void updateEntity(PackagingUpdateRequest request, RawmaterialSitePackaging entity) {
        request.packagingTypeId().ifPresent(entity::setPackagingTypeId);
        request.packSize().ifPresent(entity::setPackSize);
        request.packSizeUnitId().ifPresent(entity::setPackSizeUnitId);
    }

    /**
     * Converts a fully-loaded entity to a response DTO, embedding the provided bracket list.
     *
     * @param entity the entity (packagingType and packSizeUnit associations must be loaded)
     * @param brackets pre-mapped bracket responses for this packaging
     * @return the response DTO
     */
    public static PackagingResponse toResponse(RawmaterialSitePackaging entity, List<BracketResponse> brackets) {
        if (entity == null) {
            return null;
        }
        String typeCode = entity.getPackagingType() != null ? entity.getPackagingType().getCode() : null;
        String typeLabel = entity.getPackagingType() != null ? entity.getPackagingType().getLabel() : null;
        String unitCode = entity.getPackSizeUnit() != null ? entity.getPackSizeUnit().getCode() : null;
        return new PackagingResponse(entity.getId(), entity.getOfferId(), entity.getPackagingTypeId(), typeCode,
                typeLabel, entity.getPackSize(), entity.getPackSizeUnitId(), unitCode, brackets,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }
}

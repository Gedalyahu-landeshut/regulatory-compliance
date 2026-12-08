package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialManufacturerResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialManufacturerRequest;

import java.util.List;

/**
 * Static utility mapper for RawmaterialManufacturer entity conversions.
 *
 * <p>
 * Provides methods to convert between RawmaterialManufacturer entities and DTOs (Create/Update/Response).
 * </p>
 *
 * @since 3.1.1
 */
public final class RawmaterialManufacturerMapper {

    private RawmaterialManufacturerMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateRawmaterialManufacturerRequest to a RawmaterialManufacturer entity.
     *
     * @param request the create request DTO
     * @return a new RawmaterialManufacturer entity
     */
    public static RawmaterialManufacturer toEntity(CreateRawmaterialManufacturerRequest request) {
        return RawmaterialManufacturer.builder().rawmaterialId(request.rawmaterialId())
                .manufacturerCompanyId(request.manufacturerCompanyId()).manufacturerSiteId(request.manufacturerSiteId())
                .build();
    }

    /**
     * Converts a RawmaterialManufacturer entity to a RawmaterialManufacturerResponse DTO.
     *
     * <p>
     * Resolves the manufacturer company name from the associated {@code manufacturerCompany} relationship. For the
     * manufacturer site name, uses {@code siteName} if available, otherwise falls back to {@code city}.
     *
     * @param entity the raw material manufacturer entity
     * @return the response DTO
     */
    public static RawmaterialManufacturerResponse toResponse(RawmaterialManufacturer entity) {
        String manufacturerCompanyName =
                entity.getManufacturerCompany() != null ? entity.getManufacturerCompany().getName() : null;

        String manufacturerSiteName = null;
        if (entity.getManufacturerSite() != null) {
            manufacturerSiteName =
                    entity.getManufacturerSite().getSiteName() != null ? entity.getManufacturerSite().getSiteName()
                            : entity.getManufacturerSite().getCity();
        }

        return new RawmaterialManufacturerResponse(entity.getId(), entity.getRawmaterialId(),
                entity.getManufacturerCompanyId(), manufacturerCompanyName, entity.getManufacturerSiteId(),
                manufacturerSiteName, entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of RawmaterialManufacturer entities to a list of RawmaterialManufacturerResponse DTOs.
     *
     * @param entities the list of raw material manufacturer entities
     * @return a list of response DTOs
     */
    public static List<RawmaterialManufacturerResponse> toResponseList(List<RawmaterialManufacturer> entities) {
        return entities.stream().map(RawmaterialManufacturerMapper::toResponse).toList();
    }

    /**
     * Updates a RawmaterialManufacturer entity with values from an UpdateRawmaterialManufacturerRequest.
     *
     * <p>
     * Only non-empty Optional fields are applied to the entity.
     * </p>
     *
     * @param request the update request DTO
     * @param entity the raw material manufacturer entity to update
     */
    public static void updateEntity(UpdateRawmaterialManufacturerRequest request, RawmaterialManufacturer entity) {
        request.manufacturerCompanyId().ifPresent(entity::setManufacturerCompanyId);
        request.manufacturerSiteId().ifPresent(entity::setManufacturerSiteId);
    }
}

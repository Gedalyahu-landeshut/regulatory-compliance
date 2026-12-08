package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSiteRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SiteResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSiteRequest;
import java.util.List;

/**
 * Static utility mapper for Site entity.
 *
 * <p>
 * Converts between Site entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class SiteMapper {

    private SiteMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateSiteRequest to a Site entity.
     *
     * @param request the create request
     * @return a new Site entity
     */
    public static Site toEntity(CreateSiteRequest request) {
        return Site.builder().code(request.code()).name(request.name()).build();
    }

    /**
     * Converts a Site entity to a SiteResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static SiteResponse toResponse(Site entity) {
        return new SiteResponse(entity.getId(), entity.getCode(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Site entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<SiteResponse> toResponseList(List<Site> entities) {
        return entities.stream().map(SiteMapper::toResponse).toList();
    }

    /**
     * Updates a Site entity with values from an UpdateSiteRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateSiteRequest request, Site entity) {
        request.code().ifPresent(entity::setCode);
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}

package com.genericsoftware.regplatform.core.mapper.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateMainOriginRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateMainOriginRequest;
import java.util.List;

/**
 * Static utility mapper for MainOrigin entity.
 *
 * <p>
 * Converts between MainOrigin entities and DTOs using static methods.
 *
 * @since 4.1.1
 */
public final class MainOriginMapper {

    private MainOriginMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateMainOriginRequest to a MainOrigin entity.
     *
     * @param request the create request
     * @return a new MainOrigin entity
     */
    public static MainOrigin toEntity(CreateMainOriginRequest request) {
        return MainOrigin.builder().name(request.name()).build();
    }

    /**
     * Converts a MainOrigin entity to a MainOriginResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static MainOriginResponse toResponse(MainOrigin entity) {
        return new MainOriginResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of MainOrigin entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<MainOriginResponse> toResponseList(List<MainOrigin> entities) {
        return entities.stream().map(MainOriginMapper::toResponse).toList();
    }

    /**
     * Updates a MainOrigin entity with values from an UpdateMainOriginRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateMainOriginRequest request, MainOrigin entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}

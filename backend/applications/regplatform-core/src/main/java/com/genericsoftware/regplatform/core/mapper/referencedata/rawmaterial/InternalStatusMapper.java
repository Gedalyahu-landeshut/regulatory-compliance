package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.InternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateInternalStatusRequest;
import java.util.List;

/**
 * Static utility mapper for InternalStatus entity.
 *
 * <p>
 * Converts between InternalStatus entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class InternalStatusMapper {

    private InternalStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateInternalStatusRequest to an InternalStatus entity.
     *
     * <p>
     * The create request carries neither MP-706 flag, so a new status is not usable in formulas and is not the default
     * for new raw materials (the entity's builder defaults).
     *
     * @param request the create request
     * @return a new InternalStatus entity
     */
    public static InternalStatus toEntity(CreateInternalStatusRequest request) {
        return InternalStatus.builder().code(request.code()).color(request.color()).build();
    }

    /**
     * Converts an InternalStatus entity to an InternalStatusResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static InternalStatusResponse toResponse(InternalStatus entity) {
        return new InternalStatusResponse(entity.getId(), entity.getCode(), entity.getColor(), entity.getActive(),
                entity.getUsableInFormula(), entity.getDefaultForNewRawMaterial(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of InternalStatus entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<InternalStatusResponse> toResponseList(List<InternalStatus> entities) {
        return entities.stream().map(InternalStatusMapper::toResponse).toList();
    }

    /**
     * Updates an InternalStatus entity with values from an UpdateInternalStatusRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateInternalStatusRequest request, InternalStatus entity) {
        request.code().ifPresent(entity::setCode);
        request.color().ifPresent(entity::setColor);
        request.active().ifPresent(entity::setActive);
        request.usableInFormula().ifPresent(entity::setUsableInFormula);
        request.defaultForNewRawMaterial().ifPresent(entity::setDefaultForNewRawMaterial);
    }
}

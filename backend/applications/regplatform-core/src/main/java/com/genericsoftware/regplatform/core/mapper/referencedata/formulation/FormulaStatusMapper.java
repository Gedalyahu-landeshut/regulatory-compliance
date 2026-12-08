package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaStatusRequest;

import java.util.List;

/**
 * Static utility mapper for the FormulaStatus reference data entity (MP-612 §4.1).
 *
 * @since 1.0
 */
public final class FormulaStatusMapper {

    private FormulaStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a create request to a new entity. {@code standard} is always {@code false}: every status created through the
     * admin endpoint is a custom status, never one of the seven the specification defines.
     *
     * @param request the create request
     * @return a new, unsaved FormulaStatus entity
     */
    public static FormulaStatus toEntity(CreateFormulaStatusRequest request) {
        return FormulaStatus.builder().code(request.code()).label(request.label()).color(request.color())
                .locksComposition(request.locksComposition()).displayOrder(request.displayOrder()).standard(false)
                .build();
    }

    /**
     * Maps an entity to its response representation.
     *
     * @param entity the formula status entity
     * @return the response DTO
     */
    public static FormulaStatusResponse toResponse(FormulaStatus entity) {
        return new FormulaStatusResponse(entity.getId(), entity.getCode(), entity.getLabel(), entity.getColor(),
                entity.getLocksComposition(), entity.getDisplayOrder(), entity.getStandard(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a list of entities to their response representations.
     *
     * @param entities the formula status entities
     * @return the response DTOs
     */
    public static List<FormulaStatusResponse> toResponseList(List<FormulaStatus> entities) {
        return entities.stream().map(FormulaStatusMapper::toResponse).toList();
    }

    /**
     * Applies a partial update to an existing entity.
     *
     * <p>
     * {@code locksComposition} is applied here without checking the {@code standard} flag; the service rejects an
     * update that would alter a standard status's lock behaviour before calling this method (§4.1).
     *
     * @param request the update request
     * @param entity the entity to mutate in place
     */
    public static void updateEntity(UpdateFormulaStatusRequest request, FormulaStatus entity) {
        request.code().ifPresent(entity::setCode);
        request.label().ifPresent(entity::setLabel);
        request.color().ifPresent(entity::setColor);
        request.locksComposition().ifPresent(entity::setLocksComposition);
        request.displayOrder().ifPresent(entity::setDisplayOrder);
        request.active().ifPresent(entity::setActive);
    }
}

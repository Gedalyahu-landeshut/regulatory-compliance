package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaAuditEventTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaAuditEventTypeRequest;

import java.util.List;

/**
 * Static utility mapper for the FormulaAuditEventType reference data entity (MP-612 §6.2).
 *
 * @since 1.0
 */
public final class FormulaAuditEventTypeMapper {

    private FormulaAuditEventTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a create request to a new entity.
     *
     * @param request the create request
     * @return a new, unsaved FormulaAuditEventType entity
     */
    public static FormulaAuditEventType toEntity(CreateFormulaAuditEventTypeRequest request) {
        return FormulaAuditEventType.builder().code(request.code()).label(request.label()).build();
    }

    /**
     * Maps an entity to its response representation.
     *
     * @param entity the event type entity
     * @return the response DTO
     */
    public static FormulaAuditEventTypeResponse toResponse(FormulaAuditEventType entity) {
        return new FormulaAuditEventTypeResponse(entity.getId(), entity.getCode(), entity.getLabel(),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Maps a list of entities to their response representations.
     *
     * @param entities the event type entities
     * @return the response DTOs
     */
    public static List<FormulaAuditEventTypeResponse> toResponseList(List<FormulaAuditEventType> entities) {
        return entities.stream().map(FormulaAuditEventTypeMapper::toResponse).toList();
    }

    /**
     * Applies a partial update to an existing entity.
     *
     * @param request the update request
     * @param entity the entity to mutate in place
     */
    public static void updateEntity(UpdateFormulaAuditEventTypeRequest request, FormulaAuditEventType entity) {
        request.code().ifPresent(entity::setCode);
        request.label().ifPresent(entity::setLabel);
        request.active().ifPresent(entity::setActive);
    }
}

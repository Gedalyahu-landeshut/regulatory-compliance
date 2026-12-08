package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaAuditEvent;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.formula.FormulaAuditEventResponse;

import java.util.List;

/**
 * Static utility mapper for the FormulaAuditEvent entity (MP-612 §6.2).
 *
 * <p>
 * This mapper performs no identifier resolution: {@code previousValue} / {@code newValue} were already resolved to
 * display strings when the entry was written, which is what keeps a historical entry showing the name that was current
 * at the time of the change. It only flattens the status references to their stable codes.
 *
 * @since 1.0
 */
public final class FormulaAuditEventMapper {

    private FormulaAuditEventMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps an audit entry to its response representation.
     *
     * @param entity the audit entry
     * @return the response DTO
     */
    public static FormulaAuditEventResponse toResponse(FormulaAuditEvent entity) {
        return new FormulaAuditEventResponse(entity.getId(), entity.getFormula().getId(),
                entity.getEventType().getCode(), entity.getEventType().getLabel(), entity.getEventDate(),
                entity.getEventUser(), statusCode(entity.getFromStatus()), statusCode(entity.getToStatus()),
                entity.getAttribute(), entity.getPreviousValue(), entity.getNewValue(), entity.getReason(),
                entity.getDetail());
    }

    /**
     * Maps a list of audit entries to their response representations.
     *
     * @param entities the audit entries
     * @return the response DTOs
     */
    public static List<FormulaAuditEventResponse> toResponseList(List<FormulaAuditEvent> entities) {
        return entities.stream().map(FormulaAuditEventMapper::toResponse).toList();
    }

    /**
     * Reads a nullable status reference's stable code. Both status columns are nullable: only status transitions
     * populate them.
     *
     * @param status the status reference, possibly {@code null}
     * @return the status code, or {@code null} when no status is referenced
     */
    private static String statusCode(FormulaStatus status) {
        return status == null ? null : status.getCode();
    }
}

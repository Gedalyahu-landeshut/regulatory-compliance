package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for {@link com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition}.
 *
 * <p>
 * {@code controlledValues} was removed in 4.3 (MP-594/MP-650): vocabulary is now defined per specification row, not on
 * the definition. {@code hasUnit} replaces nothing — it is a new flag telling the spec-row form to require a unit.
 * </p>
 *
 * @since 4.2
 */
public record AnalysisDefinitionResponse(UUID id, String name, AnalysisResultType resultType, Boolean hasUnit,
        Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

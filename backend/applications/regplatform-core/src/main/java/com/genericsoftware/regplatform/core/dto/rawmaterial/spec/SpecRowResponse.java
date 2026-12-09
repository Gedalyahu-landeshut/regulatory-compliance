package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Full response DTO for a {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow}.
 *
 * <p>
 * {@code unitId}/{@code unitCode} are {@code null} unless the row's analysis definition has {@code hasUnit = true}.
 * {@code controlledValues} is empty unless {@code type = TEXT_CONTROLLED}.
 * </p>
 *
 * @since 4.2
 */
public record SpecRowResponse(UUID id, UUID analysisDefinitionId, String analysisDefinitionName, String type,
        String textValue, BigDecimal numericValue, BigDecimal minValue, BigDecimal maxValue, String referenceMethod,
        String method, String comment, UUID unitId, String unitCode, List<String> controlledValues,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

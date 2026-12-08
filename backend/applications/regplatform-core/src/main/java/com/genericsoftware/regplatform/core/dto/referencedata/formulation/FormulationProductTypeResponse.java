package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for FormulationProductType.
 *
 * @since 1.0
 */
public record FormulationProductTypeResponse(UUID id, String name, String galenicCode, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

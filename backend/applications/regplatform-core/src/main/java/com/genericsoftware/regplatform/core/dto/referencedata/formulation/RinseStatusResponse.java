package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RinseStatus.
 *
 * @since 1.0
 */
public record RinseStatusResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

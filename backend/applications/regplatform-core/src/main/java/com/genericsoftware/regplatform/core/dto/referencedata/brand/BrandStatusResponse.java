package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for BrandStatus.
 *
 * @since 1.0
 */
public record BrandStatusResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

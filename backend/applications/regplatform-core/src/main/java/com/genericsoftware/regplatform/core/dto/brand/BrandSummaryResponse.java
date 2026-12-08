package com.genericsoftware.regplatform.core.dto.brand;

import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandTypeResponse;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Lightweight response DTO for brand list rows.
 *
 * @since 1.0
 */
public record BrandSummaryResponse(UUID id, String name, String brandCode, BrandTypeResponse brandType,
        BrandStatusResponse status, String logoUrl, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Lightweight summary of a {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion}
 * used in list views.
 *
 * @since 4.2
 */
public record SpecVersionSummaryResponse(UUID id, Integer versionNumber, int rowCount, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

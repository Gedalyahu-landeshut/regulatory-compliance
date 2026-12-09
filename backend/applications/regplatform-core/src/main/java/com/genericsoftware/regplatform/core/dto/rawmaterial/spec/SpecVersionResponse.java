package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Full response DTO for a {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion}
 * including all rows.
 *
 * @since 4.2
 */
public record SpecVersionResponse(UUID id, Integer versionNumber, List<SpecRowResponse> rows, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

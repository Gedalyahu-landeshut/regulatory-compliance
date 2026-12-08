package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material code history.
 *
 * <p>
 * Represents a single code change event in the history of a raw material's site-specific code.
 *
 * @param id the code history record ID
 * @param rawmaterialId the raw material ID
 * @param siteId the site ID
 * @param siteName the site name (for display purposes)
 * @param previousCode the code value before the change
 * @param previousCodeDate when the previous code was originally assigned
 * @param createdDate when this code change occurred
 * @param createdBy who made this code change
 * @since 5.1
 */
public record RawMaterialCodeHistoryResponse(UUID id, UUID rawmaterialId, UUID siteId, String siteName,
        String previousCode, ZonedDateTime previousCodeDate, ZonedDateTime createdDate, String createdBy) {
}

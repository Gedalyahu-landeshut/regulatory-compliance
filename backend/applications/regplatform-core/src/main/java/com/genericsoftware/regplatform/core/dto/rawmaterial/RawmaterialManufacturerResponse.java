package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material manufacturer information.
 *
 * @param id the raw material manufacturer ID
 * @param rawmaterialId the raw material ID
 * @param manufacturerCompanyId the manufacturer company ID
 * @param manufacturerCompanyName the manufacturer company name
 * @param manufacturerSiteId the manufacturer site ID
 * @param manufacturerSiteName the manufacturer site name
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the association
 * @param modifiedBy the user who last modified the association
 * @since 3.1.1
 */
public record RawmaterialManufacturerResponse(UUID id, UUID rawmaterialId, UUID manufacturerCompanyId,
        String manufacturerCompanyName, UUID manufacturerSiteId, String manufacturerSiteName, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

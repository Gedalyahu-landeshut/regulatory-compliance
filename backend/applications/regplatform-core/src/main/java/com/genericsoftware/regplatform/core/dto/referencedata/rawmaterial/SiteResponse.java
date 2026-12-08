package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for Site.
 *
 * @param id the unique identifier
 * @param code the site code
 * @param name the site name
 * @param active whether the site is active
 * @param createdDate when the site was created
 * @param modifiedDate when the site was last modified
 * @param createdBy the user who created the site
 * @param modifiedBy the user who last modified the site
 * @since 1.0
 */
public record SiteResponse(UUID id, String code, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.referencedata.impurity;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for restriction list reference entity.
 *
 * @param id Restriction list UUID (primary key)
 * @param name Restriction list display name (unique)
 * @param description Description (nullable)
 * @param active whether this restriction list is active and available for selection
 * @param createdDate Creation timestamp
 * @param modifiedDate Last modification timestamp
 * @param createdBy Username who created the restriction list
 * @param modifiedBy Username who last modified the restriction list
 * @since 1.0
 */
public record RestrictionListResponse(UUID id, String name, String description, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

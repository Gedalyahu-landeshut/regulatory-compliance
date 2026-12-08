package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance alias type.
 *
 * @param id the unique identifier
 * @param name the alias type name
 * @param description the description
 * @param active whether the alias type is active
 * @param createdDate when the alias type was created
 * @param modifiedDate when the alias type was last modified
 * @param createdBy the user who created the alias type
 * @param modifiedBy the user who last modified the alias type
 * @since 1.0
 */
public record SubstanceAliasTypeResponse(UUID id, String name, String description, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for substance function reference data.
 *
 * @param id the unique identifier
 * @param name the function name
 * @param type the function type/category
 * @param active whether the function is active
 * @param createdDate when the function was created
 * @param modifiedDate when the function was last modified
 * @param createdBy the user who created the function
 * @param modifiedBy the user who last modified the function
 * @since 1.0
 */
public record SubstanceFunctionReferenceResponse(UUID id, String name, String type, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

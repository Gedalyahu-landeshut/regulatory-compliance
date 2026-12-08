package com.genericsoftware.regplatform.core.dto.referencedata.company;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for CompanyType.
 *
 * @param id the unique identifier
 * @param name the company type name
 * @param active whether the company type is active
 * @param createdDate when the company type was created
 * @param modifiedDate when the company type was last modified
 * @param createdBy the user who created the company type
 * @param modifiedBy the user who last modified the company type
 * @since 1.0
 */
public record CompanyTypeResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

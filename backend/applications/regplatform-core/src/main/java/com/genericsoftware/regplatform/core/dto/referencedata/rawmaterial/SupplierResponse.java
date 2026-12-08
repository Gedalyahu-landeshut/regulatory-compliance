package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for supplier information.
 *
 * @param id the supplier ID
 * @param code the supplier code
 * @param name the supplier name
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the supplier
 * @param modifiedBy the user who last modified the supplier
 * @since 3.1.1
 */
public record SupplierResponse(UUID id, String code, String name, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material supplier information.
 *
 * @param id the raw material supplier ID
 * @param rawmaterialId the raw material ID
 * @param supplierId the supplier ID
 * @param supplierCode the supplier code from the Supplier reference entity
 * @param supplierName the supplier name from the Supplier reference entity
 * @param createdDate the creation timestamp
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the association
 * @param modifiedBy the user who last modified the association
 * @since 3.1.1
 */
public record RawmaterialSupplierResponse(UUID id, UUID rawmaterialId, UUID supplierId, String supplierCode,
        String supplierName, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating a raw material testing status record.
 *
 * <p>
 * Supports partial updates - all fields are optional (nullable). Only provided fields will be updated on the existing
 * record. Send null for fields that should not be updated.
 *
 * @param noAnimalTestingAfterMarch2009 Compliance status for animal testing ban (null to skip update)
 * @param comment Comments about testing history or compliance notes (null to skip update)
 * @since 1.1
 */
public record UpdateRawMaterialTestingStatusRequest(Boolean noAnimalTestingAfterMarch2009,

        @Size(max = 2000, message = "{validation.comment.size}") String comment) {
}

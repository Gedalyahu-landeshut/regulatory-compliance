package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a raw material testing status record.
 *
 * <p>
 * Captures the animal testing compliance information for a raw material.
 *
 * @param noAnimalTestingAfterMarch2009 Compliance status for animal testing ban (post-2009)
 * @param comment Optional comments about testing history or compliance notes
 * @since 1.1
 */
public record CreateRawMaterialTestingStatusRequest(@NotNull(
        message = "{validation.no.animal.testing.after.march.2009.required}") Boolean noAnimalTestingAfterMarch2009,

        @Size(max = 2000, message = "{validation.comment.size}") String comment) {
}

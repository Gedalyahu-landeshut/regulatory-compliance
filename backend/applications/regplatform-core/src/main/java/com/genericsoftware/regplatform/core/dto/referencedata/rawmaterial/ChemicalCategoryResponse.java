package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for ChemicalCategory.
 *
 * @param id the unique identifier
 * @param name the name of the chemical category
 * @param active whether the chemical category is active
 * @param createdDate when the category was created
 * @param modifiedDate when the category was last modified
 * @param createdBy the user who created the category
 * @param modifiedBy the user who last modified the category
 * @since 4.1.1
 */
public record ChemicalCategoryResponse(UUID id, String name, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

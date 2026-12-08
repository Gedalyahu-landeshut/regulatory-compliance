package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material entities.
 *
 * <p>
 * Includes audit fields (createdDate, modifiedDate, createdBy, modifiedBy) for tracking changes to the raw material
 * record. Also includes origin and sustainability fields from US 4.1.1.
 *
 * @param id the unique identifier
 * @param commercialName the unique commercial name
 * @param chemicalCategoryId the ID of the associated chemical category (optional)
 * @param chemicalCategoryName the name of the associated chemical category (optional)
 * @param chemicalCategoryComposition the chemical category composition details (optional, max 2000 chars)
 * @param detailsOfOrigins details about the origins (optional, max 2000 chars)
 * @param manufacturingProcess the manufacturing process description (optional, max 2000 chars)
 * @param startingCompound the starting compound information (optional, max 2000 chars)
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record RawMaterialResponse(UUID id, String commercialName, UUID chemicalCategoryId, String chemicalCategoryName,
        String chemicalCategoryComposition, String detailsOfOrigins, String manufacturingProcess,
        String startingCompound, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}

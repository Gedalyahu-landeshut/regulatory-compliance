package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for SubstanceApplicationAndUse reference data.
 *
 * <p>
 * Contains application and use information for cosmetic regulations (e.g., "Lips", "General case", "Children under 3
 * years").
 *
 * @param id the unique identifier
 * @param name the application name
 * @param category the category (PRODUCT_FORM, TARGET_AREA, AGE_GROUP, OTHER)
 * @param description detailed description of the application
 * @param active whether the application and use is active
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record SubstanceApplicationAndUseResponse(UUID id, String name, SubstanceApplicationAndUseCategory category,
        String description, Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}

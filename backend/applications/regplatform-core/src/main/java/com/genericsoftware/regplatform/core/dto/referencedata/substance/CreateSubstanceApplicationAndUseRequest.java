package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new SubstanceApplicationAndUse.
 *
 * <p>
 * Contains application and use information for cosmetic regulations (e.g., "Lips", "General case", "Children under 3
 * years").
 *
 * @param name the application name - required, max 500 chars
 * @param category the category (PRODUCT_FORM, TARGET_AREA, AGE_GROUP, OTHER) - required
 * @param description detailed description of the application - optional, no max length
 * @since 1.0
 */
public record CreateSubstanceApplicationAndUseRequest(
        @NotBlank(message = "{validation.application.name.required}") @Size(max = 500,
                message = "{validation.application.name.size}") String name,

        @NotNull(message = "{validation.application.category.required}") SubstanceApplicationAndUseCategory category,

        String description) {
}

package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;

import java.util.Optional;

/**
 * Request DTO for updating an existing SubstanceApplicationAndUse.
 *
 * <p>
 * Contains optional fields for partial updates.
 *
 * <p>
 * <strong>Note on Validation:</strong> Validation annotations inside {@code Optional<>} are not supported due to
 * limitations in the Bean Validation + Jackson ecosystem. Validation is performed in the service layer when Optional
 * values are unwrapped. This is the recommended pattern for partial update DTOs.
 *
 * @param name the application name - optional, max 500 chars
 * @param category the category (PRODUCT_FORM, TARGET_AREA, AGE_GROUP, OTHER) - optional
 * @param description detailed description of the application - optional, no max length
 * @param active whether the application and use is active - optional
 * @since 1.0
 */
public record UpdateSubstanceApplicationAndUseRequest(Optional<String> name,
        Optional<SubstanceApplicationAndUseCategory> category, Optional<String> description, Optional<Boolean> active) {
}

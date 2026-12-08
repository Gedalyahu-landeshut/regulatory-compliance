package com.genericsoftware.regplatform.core.dto.referencedata.substance;

import java.util.Optional;

/**
 * Request DTO for updating a substance alias type.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param name the alias type name (optional, 1-50 chars when provided)
 * @param description the description (optional, max 200 chars when provided)
 * @param active whether the alias type is active (optional for partial updates)
 * @since 1.0
 */
public record UpdateSubstanceAliasTypeRequest(Optional<String> name, Optional<String> description,
        Optional<Boolean> active) {
}

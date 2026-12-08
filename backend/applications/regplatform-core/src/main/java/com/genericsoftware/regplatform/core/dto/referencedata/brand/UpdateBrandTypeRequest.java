package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import java.util.Optional;

/**
 * Request DTO for updating a BrandType (partial update support).
 *
 * @param name the brand type name (optional)
 * @param active whether the brand type is active (optional)
 * @since 1.0
 */
public record UpdateBrandTypeRequest(Optional<String> name, Optional<Boolean> active) {
}

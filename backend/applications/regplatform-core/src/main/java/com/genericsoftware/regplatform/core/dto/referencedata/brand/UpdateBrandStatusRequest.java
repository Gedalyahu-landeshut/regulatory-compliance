package com.genericsoftware.regplatform.core.dto.referencedata.brand;

import java.util.Optional;

/**
 * Request DTO for updating a BrandStatus (partial update support).
 *
 * @since 1.0
 */
public record UpdateBrandStatusRequest(Optional<String> name, Optional<Boolean> active) {
}

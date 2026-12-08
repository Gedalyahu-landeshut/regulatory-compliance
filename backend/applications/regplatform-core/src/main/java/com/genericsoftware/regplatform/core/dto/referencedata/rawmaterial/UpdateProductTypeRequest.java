package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing ProductType.
 *
 * <p>
 * All fields are optional to support partial updates.
 *
 * @param name the updated name of the product type, must be 3-200 characters if provided
 * @param active whether the product type is active (optional)
 * @since 1.0
 */
public record UpdateProductTypeRequest(Optional<String> name, Optional<Boolean> active) {
}

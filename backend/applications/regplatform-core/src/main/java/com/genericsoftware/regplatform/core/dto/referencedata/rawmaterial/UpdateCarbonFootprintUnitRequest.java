package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing CarbonFootprintUnit.
 *
 * <p>
 * All fields are optional to support partial updates.
 *
 * @param name the updated name of the carbon footprint unit, must be 1-200 characters if provided
 * @param active whether the carbon footprint unit is active (optional)
 * @since 1.0
 */
public record UpdateCarbonFootprintUnitRequest(Optional<String> name, Optional<Boolean> active) {
}

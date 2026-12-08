package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new CarbonFootprintUnit.
 *
 * @param name the name of the carbon footprint unit, must be unique and 1-200 characters
 * @since 1.0
 */
public record CreateCarbonFootprintUnitRequest(
        @NotBlank(message = "{validation.carbon.footprint.unit.name.required}") @Size(min = 1, max = 200,
                message = "{validation.carbon.footprint.unit.name.size}") String name) {
}

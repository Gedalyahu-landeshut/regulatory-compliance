package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a RawMaterialSustainabilityComponent entry.
 *
 * <p>
 * The raw material ID is provided as a path variable in the request URL, not in the request body.
 *
 * @param component the plant species or natural origin (e.g., Coconut, Palm, Soy)
 * @param certification sustainability certification (e.g., RSPO, FairTrade, COSMOS)
 * @param certificationNumber the official reference number of the certification
 * @param geographicOriginCode the country code of the component's geographic origin
 * @param displayOrder the display order for UI rendering
 * @since 4.1.1
 */
public record CreateRawMaterialSustainabilityComponentRequest(
        @NotBlank(message = "{validation.component.required}") @Size(min = 1, max = 500,
                message = "{validation.component.size}") String component,
        @Size(max = 500, message = "{validation.certification.size}") String certification,
        @Size(max = 200, message = "{validation.certification.number.size}") String certificationNumber,
        String geographicOriginCode, @NotNull(message = "{validation.display.order.required}") Integer displayOrder) {
}

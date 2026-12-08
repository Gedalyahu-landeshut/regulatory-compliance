package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for creating a new raw material manufacturer association.
 *
 * @param rawmaterialId the raw material ID (required)
 * @param manufacturerCompanyId the manufacturer company ID (required)
 * @param manufacturerSiteId the manufacturer site ID (optional)
 * @since 3.1.1
 */
public record CreateRawmaterialManufacturerRequest(
        @NotNull(message = "{validation.rawmaterial.manufacturer.rawmaterial.id.not.null}") UUID rawmaterialId,
        @NotNull(message = "{validation.rawmaterial.manufacturer.company.id.not.null}") UUID manufacturerCompanyId,
        UUID manufacturerSiteId) {
}

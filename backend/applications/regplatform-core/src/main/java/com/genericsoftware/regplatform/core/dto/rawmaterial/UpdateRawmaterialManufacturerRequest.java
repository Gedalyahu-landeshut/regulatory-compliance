package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a raw material manufacturer association (partial update support).
 *
 * @param manufacturerCompanyId the manufacturer company ID (optional)
 * @param manufacturerSiteId the manufacturer site ID (optional)
 * @since 3.1.1
 */
public record UpdateRawmaterialManufacturerRequest(Optional<UUID> manufacturerCompanyId,
        Optional<UUID> manufacturerSiteId) {
}

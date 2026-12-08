package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a RawmaterialInternalStatus (partial update support).
 *
 * @param internalStatusId the internal status ID (optional)
 * @since 1.0
 */
public record UpdateRawmaterialInternalStatusRequest(Optional<UUID> internalStatusId) {
}

package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Request DTO for creating a RawmaterialInternalStatus.
 *
 * @param rawmaterialId the raw material ID (required)
 * @param internalStatusId the internal status ID (required)
 * @since 1.0
 */
public record CreateRawmaterialInternalStatusRequest(
        @NotNull(message = "{validation.rawmaterial.internal.status.rawmaterial.id.not.null}") UUID rawmaterialId,
        @NotNull(
                message = "{validation.rawmaterial.internal.status.internal.status.id.not.null}") UUID internalStatusId) {
}

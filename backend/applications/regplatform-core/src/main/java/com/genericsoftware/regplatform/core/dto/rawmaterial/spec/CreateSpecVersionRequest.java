package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import java.util.UUID;

/**
 * Request DTO for creating a new specification version.
 *
 * <p>
 * When {@code copyFromVersionId} is provided, all rows from the referenced version are copied into the new version.
 * When absent, the new version starts empty.
 * </p>
 *
 * @since 4.2
 */
public record CreateSpecVersionRequest(UUID copyFromVersionId) {
}

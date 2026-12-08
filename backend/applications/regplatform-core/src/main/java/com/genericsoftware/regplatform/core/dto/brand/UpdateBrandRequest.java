package com.genericsoftware.regplatform.core.dto.brand;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Request DTO for updating a Brand (partial update support).
 *
 * <p>
 * Status is not exposed here; callers use the dedicated archive/restore endpoints.
 *
 * @since 1.0
 */
public record UpdateBrandRequest(Optional<String> name, Optional<String> brandCode, Optional<UUID> brandTypeId,
        Optional<Set<UUID>> companyIds, Optional<String> addressStreet, Optional<String> addressCity,
        Optional<String> addressPostcode, Optional<String> addressCountry, Optional<String> comment) {
}

package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for partially updating a PackagingType reference data entry.
 *
 * @param code the short machine-readable code (optional)
 * @param label the human-readable display label (optional)
 * @param active whether this packaging type is active (optional)
 * @since 1.0
 */
public record UpdatePackagingTypeRequest(Optional<String> code, Optional<String> label, Optional<Boolean> active) {
}

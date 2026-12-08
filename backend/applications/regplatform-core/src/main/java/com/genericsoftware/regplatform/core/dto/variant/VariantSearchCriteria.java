package com.genericsoftware.regplatform.core.dto.variant;

import java.util.Optional;
import java.util.UUID;

/**
 * Search criteria for filtering variants.
 *
 * <p>
 * All fields are wrapped in {@code Optional} to distinguish "not provided" from "provided with an empty value".
 *
 * @param projectId filter to variants belonging to a single project
 * @param search free-text search matched against variant name and code
 * @since 1.0
 */
public record VariantSearchCriteria(Optional<UUID> projectId, Optional<String> search) {
}

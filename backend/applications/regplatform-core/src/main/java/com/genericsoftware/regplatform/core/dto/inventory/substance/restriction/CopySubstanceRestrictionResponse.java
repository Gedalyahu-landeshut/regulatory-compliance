package com.genericsoftware.regplatform.core.dto.inventory.substance.restriction;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for bulk restriction copy operation.
 *
 * <p>
 * Contains list of all successfully created restriction IDs. Operation uses fail-fast behavior - if any restriction
 * fails to copy (duplicate, not found, etc.), the operation stops and throws an exception. All created restrictions up
 * to the failure point are returned.
 *
 * <p>
 * Example:
 *
 * <pre>
 * CopySubstanceRestrictionResponse response = new CopySubstanceRestrictionResponse(List.of(uuid1, uuid2, uuid3));
 * </pre>
 *
 * @param createdRestrictionIds list of IDs for all successfully created restrictions
 * @since 1.0
 */
public record CopySubstanceRestrictionResponse(List<UUID> createdRestrictionIds) {
}

package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import java.util.UUID;

/**
 * Summary DTO containing minimal restriction list information.
 *
 * <p>
 * Used in {@link ImpurityResponse} to provide lightweight restriction list data without full details.
 *
 * @param id restriction list unique identifier
 * @param name restriction list name
 * @since 1.7
 */
public record RestrictionListSummaryDto(UUID id, String name) {
}

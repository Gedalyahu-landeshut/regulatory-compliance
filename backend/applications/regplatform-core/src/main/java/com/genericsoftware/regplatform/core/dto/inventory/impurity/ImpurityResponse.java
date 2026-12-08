package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for impurity entity.
 *
 * @param id Impurity unique identifier
 * @param name Impurity name
 * @param casNumbers List of CAS numbers associated with this impurity
 * @param comment Additional comments (nullable)
 * @param restrictionLists List of restriction list summaries (ID and name) where this impurity appears
 * @param createdDate Creation timestamp
 * @param modifiedDate Last modification timestamp
 * @param createdBy Username who created the impurity
 * @param modifiedBy Username who last modified the impurity
 * @since 1.0
 */
public record ImpurityResponse(UUID id, String name, List<String> casNumbers, String comment,
        List<RestrictionListSummaryDto> restrictionLists, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}

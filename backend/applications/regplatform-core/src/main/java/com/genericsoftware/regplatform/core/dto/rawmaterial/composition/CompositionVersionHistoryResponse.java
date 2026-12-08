package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for composition version history.
 *
 * <p>
 * Lightweight DTO used in version history lists that omits entry details but includes version metadata and comments.
 * Used for displaying version timelines and change logs.
 *
 * @param id unique identifier of this composition version
 * @param versionNumber auto-incremented version number for this raw material
 * @param effectiveDate date when this version became effective
 * @param versionComment comment explaining the version change
 * @param status version status (DRAFT, ACTIVE, or SUPERSEDED)
 * @param createdDate timestamp when composition was created
 * @param modifiedDate timestamp of last modification
 * @param createdBy user who created the composition
 * @param modifiedBy user who last modified the composition
 * @since 1.0
 */
public record CompositionVersionHistoryResponse(UUID id, Integer versionNumber, LocalDate effectiveDate,
        String versionComment, CompositionStatus status, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}

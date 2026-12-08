package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for partially updating a {@code batch_analysis_type} reference data row (MP-689).
 *
 * <p>
 * Each field follows the codebase-wide partial-update contract: an omitted key and an explicit {@code null} are both
 * observed as {@link Optional#empty()} and leave the field unchanged. Neither {@code code} nor {@code label} can be
 * cleared through this endpoint, since both are {@code NOT NULL} in the database.
 *
 * <p>
 * Renaming the seeded code {@code RETEST} is possible and is not blocked here, but it silently disables the retest-date
 * proposal that branches on it — the seeded codes are not meant to be renamed.
 *
 * @since 4.5
 */
public record UpdateBatchAnalysisTypeRequest(Optional<String> code, Optional<String> label, Optional<Boolean> active) {
}

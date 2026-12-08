package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for {@code batch_analysis_type} reference data (MP-689).
 *
 * <p>
 * The kind of analysis event performed on a raw-material batch — {@code INCOMING_CONTROL} and {@code RETEST} are
 * seeded, and an administrator may add more. The batch-proposal logic branches on the literal code {@code RETEST} to
 * offer a new retest date, so that <em>code</em> is load-bearing while the label, the {@code active} flag and any
 * additional types are free.
 *
 * @since 4.5
 */
public record BatchAnalysisTypeResponse(UUID id, String code, String label, Boolean active, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

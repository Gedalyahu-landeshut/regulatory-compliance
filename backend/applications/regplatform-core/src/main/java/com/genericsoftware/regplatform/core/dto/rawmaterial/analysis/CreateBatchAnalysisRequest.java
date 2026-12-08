package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for recording a new analysis on a batch (MP-689), {@code POST /v1/batches/{batchId}/analyses}.
 *
 * <p>
 * The batch comes from the path, not the body. Three things the server owns and this request therefore does not carry:
 * <ul>
 * <li><strong>the specification snapshot</strong> — every {@code spec*} value, the unit and the controlled vocabulary
 * are derived from {@code specVersionId} (design §12.4);</li>
 * <li><strong>{@code specVersionNumber}</strong> — read from the pinned version, so the number stored beside the
 * analysis can never disagree with the version it names;</li>
 * <li><strong>every verdict</strong> — per row and for the analysis, derived by the QC rules in the same transaction
 * that writes the rows.</li>
 * </ul>
 *
 * <p>
 * {@code rows} carries results only, and it does not have to cover the pinned version: the server seeds one row per row
 * of that version (AC2) and fills in whichever results were submitted. A submitted parameter the version does not carry
 * becomes an unspecified row.
 *
 * @param analysisDate the calendar date the analysis was performed; required
 * @param performedBy who performed it, free text — the lab operator is frequently not an application user
 * @param type the {@code batch_analysis_type} <em>code</em> (e.g. {@code INCOMING_CONTROL}); must be active
 * @param specVersionId the specification version to pin, which must belong to the batch's own raw material
 * @param rows the measured results, possibly empty
 * @since 4.5
 */
public record CreateBatchAnalysisRequest(
        @NotNull(message = "{validation.batch.analysis.date.required}") LocalDate analysisDate,
        @NotBlank(message = "{validation.batch.analysis.performed.by.required}") @Size(max = 200,
                message = "{validation.batch.analysis.performed.by.size}") String performedBy,
        @NotBlank(message = "{validation.batch.analysis.type.required}") String type,
        @NotNull(message = "{validation.batch.analysis.spec.version.required}") UUID specVersionId,
        @NotNull(message = "{validation.batch.analysis.rows.required}") @Valid List<BatchAnalysisRowRequest> rows) {
}

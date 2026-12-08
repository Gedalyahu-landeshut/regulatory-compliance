package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for re-recording an Incomplete analysis (MP-689), {@code PUT /v1/batch-analyses/{analysisId}}.
 *
 * <p>
 * <strong>This is a full replacement, not a partial update, and that is why it is not a record of
 * {@code Optional<T>}.</strong> The house pattern for a partial update cannot express this operation: reopening an
 * analysis re-seeds every result row from the (possibly re-selected) specification version, so "the fields the client
 * omitted" is not a meaningful notion — an omitted row is a row that no longer exists. Every field below is applied,
 * and {@code rows} replaces the stored rows wholesale. Same shape as the create request, which is exactly what the
 * approved contract declares ({@code Omit<CreateBatchAnalysisRequest, "batchId" | "rawMaterialId">}), and the same
 * shape the sibling {@code UpdateBatchStockRequest} already uses on this aggregate.
 *
 * <p>
 * The server still owns the specification snapshot, {@code specVersionNumber} and every verdict — see
 * {@link CreateBatchAnalysisRequest}.
 *
 * <p>
 * Three states refuse the update outright, each with a 409: the analysis is cancelled, its pinned specification version
 * has since been deleted (re-deriving the snapshot would re-stamp criteria it was never judged against), or it is
 * frozen — it already carries a settled Conforming / Non-conforming verdict (AC5).
 *
 * @param analysisDate the calendar date the analysis was performed; required
 * @param performedBy who performed it, free text
 * @param type the {@code batch_analysis_type} <em>code</em>; must be active
 * @param specVersionId the specification version to pin, which must belong to the batch's own raw material
 * @param rows the measured results, replacing the stored rows wholesale
 * @since 4.5
 */
public record UpdateBatchAnalysisRequest(
        @NotNull(message = "{validation.batch.analysis.date.required}") LocalDate analysisDate,
        @NotBlank(message = "{validation.batch.analysis.performed.by.required}") @Size(max = 200,
                message = "{validation.batch.analysis.performed.by.size}") String performedBy,
        @NotBlank(message = "{validation.batch.analysis.type.required}") String type,
        @NotNull(message = "{validation.batch.analysis.spec.version.required}") UUID specVersionId,
        @NotNull(message = "{validation.batch.analysis.rows.required}") @Valid List<BatchAnalysisRowRequest> rows) {
}

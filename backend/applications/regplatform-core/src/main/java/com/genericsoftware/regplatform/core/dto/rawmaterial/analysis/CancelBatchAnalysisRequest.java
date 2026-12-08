package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for cancelling a batch analysis (MP-689 AC7), {@code PATCH /v1/batch-analyses/{analysisId}/cancellation}.
 *
 * <p>
 * The reason is mandatory and must be non-blank. Cancelling never deletes: the analysis stays listed and readable,
 * struck through, and is excluded from every verdict and every count — a QC record of what was measured is evidence
 * even once it is withdrawn.
 *
 * @param reason why the analysis was cancelled; required, stored trimmed
 * @since 4.5
 */
public record CancelBatchAnalysisRequest(
        @NotBlank(message = "{validation.batch.analysis.cancellation.reason.required}") String reason) {
}

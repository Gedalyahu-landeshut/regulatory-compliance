package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a {@code batch_analysis_type} reference data row (MP-689).
 *
 * <p>
 * {@code active} is not accepted here: a newly created type is always active, following the reference-data convention.
 * Deactivating one is an update.
 *
 * @since 4.5
 */
public record CreateBatchAnalysisTypeRequest(
        @NotBlank(message = "{validation.batch.analysis.type.code.required}") @Size(max = 50,
                message = "{validation.batch.analysis.type.code.size}") String code,
        @NotBlank(message = "{validation.batch.analysis.type.label.required}") @Size(max = 150,
                message = "{validation.batch.analysis.type.label.size}") String label) {
}

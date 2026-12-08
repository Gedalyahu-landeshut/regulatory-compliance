package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for assigning an SPM status assessment to a raw material.
 *
 * <p>
 * The SPM status ID is required, while assessment details are optional and can be populated later through updates.
 * </p>
 *
 * @since 1.0
 */
public record CreateRawMaterialSpmStatusRequest(
        @NotNull(message = "{validation.raw.material.spm.status.id.required}") UUID spmStatusId,

        @Size(max = 1000,
                message = "{validation.raw.material.spm.status.justification.size}") String statusJustification,

        @Size(max = 500, message = "{validation.raw.material.spm.assessment.method.size}") String assessmentMethod,

        @Size(max = 5000, message = "{validation.raw.material.spm.status.results.size}") String results) {
}

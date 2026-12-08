package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new SPM (Synthetic Polymer Microparticles) status record.
 *
 * <p>
 * The status value must be unique across all SPM status records. Other fields are optional and can be populated later
 * through updates.
 * </p>
 *
 * @since 1.0
 */
public record CreateSpmStatusRequest(
        @NotBlank(message = "{validation.spm.status.value.required}") @Size(min = 1, max = 100,
                message = "{validation.spm.status.value.size}") String statusValue,

        @Size(max = 1000, message = "{validation.spm.status.justification.size}") String statusJustification,

        @Size(max = 500, message = "{validation.spm.assessment.method.size}") String assessmentMethod,

        @Size(max = 5000, message = "{validation.spm.status.results.size}") String results) {
}

package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a custom {@code batch_status} reference data row (MP-647).
 *
 * <p>
 * {@code standard} and {@code system} are never accepted from the client: every status created through this endpoint is
 * a custom, admin-added status, so both flags are fixed to {@code false} by the mapper regardless of request content.
 *
 * @since 1.0
 */
public record CreateBatchStatusRequest(
        @NotBlank(message = "{validation.batch.status.code.required}") @Size(max = 50,
                message = "{validation.batch.status.code.size}") String code,
        @NotBlank(message = "{validation.batch.status.label.required}") @Size(max = 100,
                message = "{validation.batch.status.label.size}") String label,
        @NotBlank(message = "{validation.batch.status.color.required}") @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                message = "{validation.batch.status.color.pattern}") String color) {
}

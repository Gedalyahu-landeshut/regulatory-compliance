package com.genericsoftware.regplatform.core.dto.warning;

import com.genericsoftware.regplatform.core.domain.warning.Pictogram;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a new RawMaterialWarning.
 *
 * @param alertLabelId the unique identifier of the alert label
 * @param pictogram the pictogram indicator (GREEN, RED, QUESTION, NA)
 * @param notes optional notes or additional information related to the warning (max 2000 chars)
 * @since 1.0
 */
public record CreateWarningRequest(@NotNull(message = "{validation.warning.alert.label.required}") UUID alertLabelId,

        @NotNull(message = "{validation.warning.pictogram.required}") Pictogram pictogram,

        @Size(max = 2000, message = "{validation.warning.notes.size}") String notes) {
}

package com.genericsoftware.regplatform.core.dto.warning;

import com.genericsoftware.regplatform.core.domain.warning.Pictogram;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating a RawMaterialWarning.
 *
 * <p>
 * All fields are optional for partial updates. Send null to keep existing values.
 *
 * @param pictogram optional new pictogram indicator (GREEN, RED, QUESTION, NA)
 * @param notes optional new notes or additional information related to the warning (max 2000 chars, null to keep
 * existing)
 * @since 1.0
 */
public record UpdateWarningRequest(Pictogram pictogram,

        @Size(max = 2000, message = "{validation.warning.notes.size}") String notes) {
}

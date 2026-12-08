package com.genericsoftware.regplatform.core.dto.warning;

import com.genericsoftware.regplatform.core.domain.warning.Pictogram;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Response DTO for RawMaterialWarning.
 *
 * @param id the unique identifier
 * @param rawMaterialId the unique identifier of the raw material
 * @param alertLabel the alert label information
 * @param pictogram the pictogram indicator (GREEN, RED, QUESTION, NA)
 * @param notes optional notes or additional information related to the warning
 * @param createdDate when the warning was created
 * @param modifiedDate when the warning was last modified
 * @param createdBy the user who created the warning
 * @param modifiedBy the user who last modified the warning
 * @since 1.0
 */
public record WarningResponse(UUID id, UUID rawMaterialId, AlertLabelResponse alertLabel, Pictogram pictogram,
        Optional<String> notes, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}

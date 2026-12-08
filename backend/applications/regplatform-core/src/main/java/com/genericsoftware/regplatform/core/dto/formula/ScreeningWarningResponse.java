package com.genericsoftware.regplatform.core.dto.formula;

import com.genericsoftware.regplatform.core.domain.warning.Pictogram;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * One raw material's warning for one alert label, as a Screening cell shows it (MP-727).
 *
 * @param alertLabelId the alert label the warning belongs to
 * @param pictogram the pictogram ({@code GREEN}, {@code RED}, {@code QUESTION} or {@code NA})
 * @param notes the warning's notes, {@code ""} when none are stored
 * @param lastUpdatedAt when the warning was last modified, or when it was created if it was never modified;
 * {@code null} only when neither audit date is stored (audit columns are nullable for system writes)
 * @since 1.0
 */
public record ScreeningWarningResponse(UUID alertLabelId, Pictogram pictogram, String notes,
        ZonedDateTime lastUpdatedAt) {
}

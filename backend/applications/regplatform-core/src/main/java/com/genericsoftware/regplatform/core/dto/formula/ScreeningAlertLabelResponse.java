package com.genericsoftware.regplatform.core.dto.formula;

import java.util.UUID;

/**
 * One active alert label as the Screening tab shows it (MP-727): a column the formulator can select.
 *
 * @param id the alert label id, which {@link ScreeningWarningResponse#alertLabelId()} refers to
 * @param name the alert label name, the column header
 * @since 1.0
 */
public record ScreeningAlertLabelResponse(UUID id, String name) {
}

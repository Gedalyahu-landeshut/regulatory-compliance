package com.genericsoftware.regplatform.core.dto.warning;

import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating an AlertLabel.
 *
 * <p>
 * All fields are optional for partial updates. Null values are ignored (field not updated).
 *
 * @param name optional new name for the alert label (null = don't update)
 * @param active whether this alert label is active and available for selection
 * @since 1.0
 */
public record UpdateAlertLabelRequest(
        @Size(min = 1, max = 255, message = "{validation.alert.label.name.size}") String name,
        Optional<Boolean> active) {
}

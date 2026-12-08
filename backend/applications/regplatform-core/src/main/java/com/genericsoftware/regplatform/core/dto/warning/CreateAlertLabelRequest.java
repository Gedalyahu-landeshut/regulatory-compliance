package com.genericsoftware.regplatform.core.dto.warning;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new AlertLabel.
 *
 * @param name the unique name of the alert label
 * @since 1.0
 */
public record CreateAlertLabelRequest(@NotBlank(message = "{validation.alert.label.name.required}") @Size(min = 1,
        max = 255, message = "{validation.alert.label.name.size}") String name) {
}

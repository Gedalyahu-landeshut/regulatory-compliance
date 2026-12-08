package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating an action.
 *
 * <p>
 * The name is trimmed (every leading and trailing space character, including U+00A0) before it is checked for
 * uniqueness and stored. A name that is empty once trimmed is refused with a 400.
 *
 * @param name the action name, required, at most 255 characters; unique ignoring case
 * @param active whether the action is active; optional, {@code null} means active
 * @since 1.0
 */
public record CreateActionRequest(@NotBlank(message = "{validation.action.name.required}") @Size(max = 255,
        message = "{validation.action.name.size}") String name, Boolean active) {
}

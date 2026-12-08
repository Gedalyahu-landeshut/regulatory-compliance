package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a RinseStatus.
 *
 * @since 1.0
 */
public record CreateRinseStatusRequest(@NotBlank(message = "{validation.rinse.status.name.required}") @Size(max = 100,
        message = "{validation.rinse.status.name.size}") String name) {
}

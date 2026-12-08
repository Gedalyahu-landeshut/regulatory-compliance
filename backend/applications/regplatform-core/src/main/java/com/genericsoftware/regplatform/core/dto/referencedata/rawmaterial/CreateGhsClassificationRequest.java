package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsClassificationRequest(@NotBlank(message = "{validation.ghs.classification.name.required}") @Size(
        max = 255, message = "{validation.ghs.classification.name.size}") String name) {
}

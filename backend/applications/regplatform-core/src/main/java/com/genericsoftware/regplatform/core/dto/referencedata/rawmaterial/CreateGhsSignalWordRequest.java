package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsSignalWordRequest(@NotBlank(message = "{validation.ghs.signal.word.name.required}") @Size(
        max = 50, message = "{validation.ghs.signal.word.name.size}") String name) {
}

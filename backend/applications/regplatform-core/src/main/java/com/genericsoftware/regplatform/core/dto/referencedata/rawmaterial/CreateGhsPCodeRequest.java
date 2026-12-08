package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsPCodeRequest(
        @NotBlank(message = "{validation.ghs.p.code.code.required}") @Size(max = 30,
                message = "{validation.ghs.p.code.code.size}") String code,

        @NotBlank(message = "{validation.ghs.p.code.safety.phrase.required}") String safetyPhrase) {
}

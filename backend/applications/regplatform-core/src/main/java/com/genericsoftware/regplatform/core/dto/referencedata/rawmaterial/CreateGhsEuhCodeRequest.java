package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsEuhCodeRequest(
        @NotBlank(message = "{validation.ghs.euh.code.code.required}") @Size(max = 20,
                message = "{validation.ghs.euh.code.code.size}") String code,

        @NotBlank(message = "{validation.ghs.euh.code.legal.text.required}") String legalText) {
}

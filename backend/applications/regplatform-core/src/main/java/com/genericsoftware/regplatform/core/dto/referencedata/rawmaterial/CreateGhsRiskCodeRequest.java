package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsRiskCodeRequest(
        @NotBlank(message = "{validation.ghs.risk.code.code.required}") @Size(max = 10,
                message = "{validation.ghs.risk.code.code.size}") String code,

        @NotBlank(message = "{validation.ghs.risk.code.name.required}") @Size(max = 100,
                message = "{validation.ghs.risk.code.name.size}") String name) {
}

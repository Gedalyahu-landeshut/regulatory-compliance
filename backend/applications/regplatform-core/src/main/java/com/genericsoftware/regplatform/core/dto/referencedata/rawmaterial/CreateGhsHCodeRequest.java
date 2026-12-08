package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsHCodeRequest(
        @NotBlank(message = "{validation.ghs.h.code.code.required}") @Size(max = 20,
                message = "{validation.ghs.h.code.code.size}") String code,

        @NotBlank(message = "{validation.ghs.h.code.hazard.statement.required}") String hazardStatement) {
}

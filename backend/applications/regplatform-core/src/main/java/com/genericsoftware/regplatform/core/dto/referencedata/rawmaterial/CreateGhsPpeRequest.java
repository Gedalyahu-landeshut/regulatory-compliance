package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGhsPpeRequest(@NotBlank(message = "{validation.ghs.ppe.description.required}") @Size(max = 255,
        message = "{validation.ghs.ppe.description.size}") String description) {
}

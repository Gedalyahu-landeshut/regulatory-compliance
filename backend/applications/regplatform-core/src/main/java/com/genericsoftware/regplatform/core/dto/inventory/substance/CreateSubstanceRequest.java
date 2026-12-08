package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateSubstanceRequest(@NotBlank(message = "EU name is required") String euName,

        @NotBlank(message = "US name is required") String usName,

        @NotNull boolean allergens26,

        String regulatoryNotes,

        List<SubstanceIdentifierRequest> identifiers) {
}

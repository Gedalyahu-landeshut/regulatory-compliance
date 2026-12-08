package com.genericsoftware.regplatform.core.dto.inventory.inci;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateInciRequest(@NotBlank(message = "Name is required") @Size(max = 200) String name,

        @Size(max = 200) String annexReference,

        @Size(max = 200) String usMonograph,

        @Size(max = 200) String euInventorySource,

        @Size(max = 200) String usInventorySource,

        @Size(max = 2000) String comment) {
}

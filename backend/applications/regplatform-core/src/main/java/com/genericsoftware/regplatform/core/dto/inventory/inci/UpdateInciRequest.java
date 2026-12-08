package com.genericsoftware.regplatform.core.dto.inventory.inci;

import java.util.Optional;

public record UpdateInciRequest(Optional<String> name, Optional<String> annexReference, Optional<String> usMonograph,
        Optional<String> euInventorySource, Optional<String> usInventorySource, Optional<String> comment) {
}

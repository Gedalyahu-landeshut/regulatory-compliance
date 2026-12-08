package com.genericsoftware.regplatform.core.dto.inventory.substance;

import java.util.List;
import java.util.Optional;

public record UpdateSubstanceRequest(Optional<String> euName, Optional<String> usName, Optional<Boolean> allergens26,
        Optional<String> regulatoryNotes, Optional<List<SubstanceIdentifierRequest>> identifiers) {
}

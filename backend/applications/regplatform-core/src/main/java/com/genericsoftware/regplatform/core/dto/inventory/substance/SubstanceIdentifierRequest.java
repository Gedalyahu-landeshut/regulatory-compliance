package com.genericsoftware.regplatform.core.dto.inventory.substance;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Request DTO for creating or updating substance identifiers with collections of CAS and EINECS numbers. At least one
 * CAS or EINECS number must be provided.
 */
public record SubstanceIdentifierRequest(Set<String> casNumbers, Set<String> einecsNumbers,
        @Size(max = 200, message = "{validation.source.size}") String source) {

    /**
     * Validate that at least one identifier (CAS or EINECS) is provided.
     *
     * @return true if at least one identifier is present
     */
    @AssertTrue(message = "{validation.identifier.at.least.one}")
    public boolean isAtLeastOneIdentifier() {
        return (casNumbers != null && !casNumbers.isEmpty()) || (einecsNumbers != null && !einecsNumbers.isEmpty());
    }
}

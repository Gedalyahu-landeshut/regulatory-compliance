package com.genericsoftware.regplatform.core.dto.inventory.substance;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Response DTO for substance identifiers with collections of CAS and EINECS numbers.
 *
 * <p>
 * Contains identifier information for a substance and audit fields for tracking changes. Each identifier can have
 * multiple CAS and EINECS numbers from the same source.
 *
 * @param id the unique identifier
 * @param casNumbers the collection of CAS numbers
 * @param einecsNumbers the collection of EINECS numbers
 * @param source the source or reference for this identifier collection
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 2.0
 */
public record SubstanceIdentifierResponse(UUID id, Set<String> casNumbers, Set<String> einecsNumbers, String source,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

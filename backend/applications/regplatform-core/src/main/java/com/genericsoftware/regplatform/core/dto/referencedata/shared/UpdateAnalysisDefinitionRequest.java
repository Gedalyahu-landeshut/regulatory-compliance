package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import java.util.Optional;

/**
 * Request DTO for partially updating an existing
 * {@link com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition}.
 *
 * <p>
 * All fields are {@link Optional}; only present values are applied. Note: {@code resultType} is intentionally not
 * updatable — changing the type of an existing definition would invalidate historical spec rows that reference it.
 * {@code controlledValues} was removed in 4.3 (MP-594/MP-650); vocabulary now lives on the specification row.
 * </p>
 *
 * @since 4.2
 */
public record UpdateAnalysisDefinitionRequest(Optional<String> name, Optional<Boolean> hasUnit,
        Optional<Boolean> active) {
}

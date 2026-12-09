package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for partially updating a specification row.
 *
 * <p>
 * {@code analysisDefinitionId} and {@code type} are not updatable once a row is created — delete and re-create the row
 * to change the definition.
 * </p>
 *
 * <p>
 * {@code unitId} follows the standard partial-update contract: an omitted key or an explicit {@code null} both leave
 * the row's unit untouched (Jackson collapses both to {@code Optional.empty()}); there is no way to clear an
 * already-set unit through this endpoint.
 * </p>
 *
 * <p>
 * {@code controlledValues} is <strong>add-only</strong>: any value in this list that is not already present in the
 * row's vocabulary is inserted as a new {@code spec_row_controlled_value}; values already saved are never updated or
 * removed, even if this list omits them.
 * </p>
 *
 * @since 4.2
 */
public record UpdateSpecRowRequest(Optional<String> textValue, Optional<BigDecimal> numericValue,
        Optional<BigDecimal> minValue, Optional<BigDecimal> maxValue, Optional<String> referenceMethod,
        Optional<String> method, Optional<String> comment, Optional<UUID> unitId, List<String> controlledValues) {
}

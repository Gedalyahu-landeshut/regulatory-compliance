package com.genericsoftware.regplatform.core.dto.rawmaterial.spec;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for adding a specification row to a version.
 *
 * <p>
 * Business rules (validated in service):
 * <ul>
 * <li>{@code analysisDefinitionId} must reference an active definition.</li>
 * <li>{@code textValue} and {@code numericValue} are mutually exclusive.</li>
 * <li>When both {@code minValue} and {@code maxValue} are present, {@code minValue ≤ maxValue}.</li>
 * <li>When the referenced definition has {@code resultType = TEXT_CONTROLLED}, {@code controlledValues} must carry at
 * least one value.</li>
 * <li>{@code unitId} is required when the referenced definition has {@code hasUnit = true}, and rejected when it does
 * not.</li>
 * </ul>
 * </p>
 *
 * @since 4.2
 */
public record CreateSpecRowRequest(

        @NotNull(message = "{validation.spec.row.analysis.definition.required}") UUID analysisDefinitionId,

        String textValue, BigDecimal numericValue, BigDecimal minValue, BigDecimal maxValue, String referenceMethod,
        String method, String comment,

        /**
         * The unit this row's value is expressed in. Required when the analysis definition has {@code hasUnit = true},
         * rejected otherwise.
         */
        UUID unitId,

        /**
         * The row's own vocabulary, required (at least one entry) when the analysis definition has
         * {@code resultType = TEXT_CONTROLLED}. Ignored for other result types.
         */
        List<String> controlledValues) {
}

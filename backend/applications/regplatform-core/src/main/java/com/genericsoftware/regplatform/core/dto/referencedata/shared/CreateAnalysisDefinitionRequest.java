package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for creating a new
 * {@link com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition}.
 *
 * <p>
 * {@code controlledValues} was removed in 4.3 (MP-594/MP-650): the vocabulary for a {@code TEXT_CONTROLLED} definition
 * is now defined on each specification row that references it, not on the definition itself.
 * </p>
 *
 * @since 4.2
 */
public record CreateAnalysisDefinitionRequest(

        @NotBlank(message = "{validation.analysis.definition.name.required}") @Size(max = 200,
                message = "{validation.analysis.definition.name.size}") String name,

        @NotNull(message = "{validation.analysis.definition.result.type.required}") AnalysisResultType resultType,

        /**
         * Whether specification rows using this definition must carry a unit; defaults to false if not specified.
         */
        Optional<Boolean> hasUnit,

        /**
         * Active status; defaults to true if not specified.
         */
        Optional<Boolean> active) {
}

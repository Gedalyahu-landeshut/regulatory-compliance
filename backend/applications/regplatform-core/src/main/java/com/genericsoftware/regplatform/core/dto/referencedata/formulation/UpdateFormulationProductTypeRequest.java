package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.util.Optional;

/**
 * Request DTO for updating a FormulationProductType (partial update support).
 *
 * @since 1.0
 */
public record UpdateFormulationProductTypeRequest(Optional<String> name, Optional<String> galenicCode,
        Optional<Boolean> active) {
}

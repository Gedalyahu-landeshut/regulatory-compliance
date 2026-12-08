package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAliasTypeResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Response DTO representing a substance alias type with all its assigned INCI values.
 *
 * <p>
 * Groups all INCI assignments for a specific alias type. If the alias type has no assignments for the substance, the
 * values list will be empty.
 *
 * @param aliasType the alias type reference data with audit fields
 * @param values list of INCI values assigned to this alias type for the substance (empty if none)
 * @since 1.0
 */
public record SubstanceAliasTypeWithValuesResponse(@NotNull @Valid SubstanceAliasTypeResponse aliasType,
        @NotNull List<SubstanceAliasValueResponse> values) {
}

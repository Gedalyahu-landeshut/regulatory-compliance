package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for substance search/autocomplete.
 *
 * <p>
 * Lightweight DTO returned by substance search endpoint for autocomplete/dropdown selection during composition entry
 * creation. Contains all available identifiers (CAS, EINECS) and allergen information to help users make informed
 * selections.
 *
 * @param substanceId UUID of the substance
 * @param inciNameEu INCI name for EU regulations
 * @param inciNameUs INCI name for US regulations
 * @param casNumbers all CAS numbers available for this substance (flattened from all identifiers)
 * @param einecsNumbers all EINECS numbers available for this substance (flattened from all identifiers)
 * @param isAllergen true if substance.allergens26 = true (visual indicator for frontend)
 * @param allergenGroupNames list of allergen group names if isAllergen = true
 * @since 1.0
 */
public record SubstanceSearchResponse(UUID substanceId, String inciNameEu, String inciNameUs, List<String> casNumbers,
        List<String> einecsNumbers, Boolean isAllergen, List<String> allergenGroupNames) {
}

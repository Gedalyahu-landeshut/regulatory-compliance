package com.genericsoftware.regplatform.core.dto.inventory.substance;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Substance entities.
 *
 * <p>
 * Contains substance information with EU and US nomenclature, regulatory metadata, associated identifiers, class
 * assignments, family assignments, allergen group assignments, function assignment, function inventory assignments, and
 * audit fields for tracking changes.
 *
 * @param id the unique identifier
 * @param euName the EU INCI name (linked to Inci entity)
 * @param usName the US monograph name (linked to Inci entity)
 * @param allergens26 whether the substance is a known allergen (EU regulation)
 * @param regulatoryNotes regulatory notes and restrictions
 * @param identifiers list of substance identifiers (CAS numbers, EINECS, etc.)
 * @param substanceClass the substance's class (one-to-one relationship, optional)
 * @param families list of substance family assignments (many-to-many relationship, empty if none)
 * @param allergenGroups list of assigned allergen groups (many-to-many relationship, empty if none)
 * @param function the substance's primary function assignment (one-to-one relationship, optional)
 * @param functionInventories list of function inventory assignments (many-to-many relationship, empty if none)
 * @param createdDate the timestamp when the record was created
 * @param modifiedDate the timestamp of the last modification
 * @param createdBy the username who created the record
 * @param modifiedBy the username who last modified the record
 * @since 1.0
 */
public record SubstanceResponse(UUID id, String euName, String usName, Boolean allergens26, String regulatoryNotes,
        List<SubstanceIdentifierResponse> identifiers, SubstanceClassAssignmentResponse substanceClass,
        List<SubstanceFamilyAssignmentResponse> families, List<SubstanceAllergenGroupAssignmentResponse> allergenGroups,
        SubstanceFunctionResponse function, List<SubstanceFunctionInventoryAssignmentResponse> functionInventories,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

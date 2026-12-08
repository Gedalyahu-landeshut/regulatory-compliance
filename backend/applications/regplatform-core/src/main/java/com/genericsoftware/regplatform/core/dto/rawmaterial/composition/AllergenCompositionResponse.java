package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for an allergen composition entry.
 *
 * <p>
 * Contains complete information about an allergen including:
 * <ul>
 * <li>Substance identification (INCI names, structured identifiers with CAS/EINECS per source)</li>
 * <li>User's selected substance identifier (from available identifiers)</li>
 * <li>Usage percentages (used, min, max)</li>
 * <li>Origins and REACH information</li>
 * <li>Associated allergen groups</li>
 * <li>Audit information (created/modified timestamps and users)</li>
 * </ul>
 *
 * @param id unique identifier of this allergen entry
 * @param substanceId UUID of the allergen substance
 * @param inciNameEu INCI name for EU regulations
 * @param inciNameUs INCI name for US regulations
 * @param identifiers all substance identifiers with their CAS/EINECS numbers grouped by source
 * @param selectedIdentifierId the substance identifier selected by user (nullable)
 * @param percentageUsed the allergen usage percentage
 * @param percentageMin optional minimum percentage
 * @param percentageMax optional maximum percentage
 * @param origins optional origin information
 * @param reachRegistrationNumber optional REACH registration number
 * @param allergenGroupNames list of allergen group names this substance belongs to (e.g., "26 Allergens")
 * @param aliasNames the substance's alias INCI names keyed by alias-type id (MP-690 Delta 1 item 4a); empty when none,
 * blank values omitted. Batch-loaded for the whole composition in one query
 * @param createdDate timestamp when entry was created
 * @param modifiedDate timestamp of last modification
 * @param createdBy user who created the entry
 * @param modifiedBy user who last modified the entry
 * @since 1.0
 */
public record AllergenCompositionResponse(UUID id, UUID substanceId, String inciNameEu, String inciNameUs,
        List<SubstanceIdentifierResponse> identifiers, UUID selectedIdentifierId, BigDecimal percentageUsed,
        BigDecimal percentageMin, BigDecimal percentageMax, String origins, String reachRegistrationNumber,
        List<String> allergenGroupNames, Map<String, String> aliasNames, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.util.UUID;

/**
 * Lightweight projection of a raw material matching the formula-candidate search (MP-690 AC2): just what the ranking
 * needs, so every match can be ranked before the limit is applied.
 *
 * @param rawMaterialId the raw material id
 * @param commercialName the commercial name, the tie-breaker
 * @param rawMaterialSiteCode the material's code at the searched site, the primary ranking key; {@code null} when none
 * @since 1.0
 */
public record RawMaterialCandidateRow(UUID rawMaterialId, String commercialName, String rawMaterialSiteCode) {
}

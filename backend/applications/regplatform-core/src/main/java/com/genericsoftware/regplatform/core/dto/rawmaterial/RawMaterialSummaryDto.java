package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.UUID;

/**
 * Lightweight summary DTO for raw material display in lists (favorites, recent, search results).
 *
 * <p>
 * Contains only essential fields for quick access features like command palette search. This DTO is optimized for
 * performance by excluding full entity details and audit fields.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * RawMaterialSummaryDto summary =
 *         new RawMaterialSummaryDto(rawMaterial.getId(), rawMaterial.getCommercialName(), "TIO2-STD-001", // Code MP
 *                 "CI 77891", // INCI name
 *                 "BASF" // Supplier
 *         );
 * </pre>
 *
 * @param id the unique identifier
 * @param commercialName the commercial name of the raw material
 * @param codeMP the raw material code (site-specific, if available)
 * @param inciName the INCI name (if available)
 * @param supplier the supplier name (if available)
 * @since 1.0
 */
public record RawMaterialSummaryDto(UUID id, String commercialName, String codeMP, String inciName, String supplier) {

    /**
     * Creates a summary DTO with only ID and commercial name (minimal info).
     *
     * @param id the unique identifier
     * @param commercialName the commercial name
     * @return a summary DTO with optional fields as null
     */
    public static RawMaterialSummaryDto minimal(UUID id, String commercialName) {
        return new RawMaterialSummaryDto(id, commercialName, null, null, null);
    }
}

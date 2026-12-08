package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for raw material search results.
 *
 * <p>
 * Returns raw material information along with site-specific details, supplier, and internal status. When a raw material
 * is associated with multiple sites, it will appear as multiple rows (one per site). If a raw material has no site
 * associations, it will appear once with null site-related fields.
 *
 * <p>
 * Audit fields (createdDate, modifiedDate, createdBy, modifiedBy) are from the raw material entity.
 *
 * @param rawMaterialId the unique identifier of the raw material
 * @param commercialName the commercial name of the raw material
 * @param siteCode the code of the site (null if no site association)
 * @param rawMaterialCode the site-specific raw material code (null if no site association)
 * @param supplierCode the supplier code (null if no supplier assigned)
 * @param manufacturerCompanyName the manufacturer company name (null if no manufacturer assigned)
 * @param internalStatusName the internal status code (null if no status assigned)
 * @param internalStatusColorCode the internal status color in hex format (null if no status assigned)
 * @param internalStatusUsableInFormula whether the raw material may be used in a formula composition: its internal
 * status is flagged usable in formulas (MP-706). Never null - {@code false} when no status is assigned
 * @param createdDate the timestamp when the raw material was created
 * @param modifiedDate the timestamp of the last modification to the raw material
 * @param createdBy the username who created the raw material
 * @param modifiedBy the username who last modified the raw material
 * @since 1.0
 */
public record RawMaterialSearchResponse(UUID rawMaterialId, String commercialName, String siteCode,
        String rawMaterialCode, String supplierCode, String manufacturerCompanyName, String internalStatusName,
        String internalStatusColorCode, Boolean internalStatusUsableInFormula, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.dto.company;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a raw material in a company's "where used" list.
 *
 * <p>
 * Represents a raw material where the given company is listed as the manufacturer, the supplier (on at least one of its
 * sites), or both. A raw material with multiple supplier sites produces one row per site, so the same raw material and
 * manufacturer may appear on multiple rows with different supplier/site pairs.
 *
 * @param id the raw material ID
 * @param commercialName the raw material's commercial name
 * @param manufacturerName the manufacturer company name, or {@code null} if none is set
 * @param supplierName the supplier company name for this row's site, or {@code null} if none is set
 * @param siteName the site name for this row, or {@code null} if the raw material has no site association
 * @param rawMaterialCode the site-specific raw material code for this row's site, or {@code null} if none is set
 * @param productTypeName the product type name from the raw material's description, or {@code null} if none is set
 * @param createdDate when the raw material was created
 * @param modifiedDate when the raw material was last modified
 * @param createdBy the user who created the raw material
 * @param modifiedBy the user who last modified the raw material
 * @since 1.0
 */
public record CompanyRawMaterialResponse(UUID id, String commercialName, String manufacturerName, String supplierName,
        String siteName, String rawMaterialCode, String productTypeName, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

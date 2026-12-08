package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawmaterialSite.
 *
 * <p>
 * Every foreign key is returned alongside its resolved display value — {@code siteCode}/{@code siteName},
 * {@code unitCode}/{@code unitName}, {@code currencyName}, {@code supplierCompanyName} — so a client can render a row
 * without a second lookup. {@code unitId}, {@code unitCode} and {@code unitName} are {@code null} together, matching
 * {@code BatchResponse} in this package.
 *
 * @param id the unique identifier
 * @param rawmaterialId the raw material ID
 * @param siteId the site ID
 * @param rawmaterialCode the raw material code for this site
 * @param siteCode the site code from the Site reference entity
 * @param siteName the site name from the Site reference entity
 * @param pricePerUnit the price per unit (4 decimal places)
 * @param unitId the unit ID
 * @param unitCode the unit code from the Unit reference entity (e.g. "Kg")
 * @param unitName the unit name from the Unit reference entity (e.g. "Kilogram")
 * @param supplierCompanyId the supplier company ID
 * @param supplierCompanyName the supplier company name
 * @param currencyCode the ISO 4217 currency code
 * @param currencyName the currency display name
 * @param createdDate when the raw material site was created
 * @param modifiedDate when the raw material site was last modified
 * @param createdBy the user who created the raw material site
 * @param modifiedBy the user who last modified the raw material site
 * @since 1.0
 */
public record RawmaterialSiteResponse(UUID id, UUID rawmaterialId, UUID siteId, String rawmaterialCode, String siteCode,
        String siteName, BigDecimal pricePerUnit, UUID unitId, String unitCode, String unitName, UUID supplierCompanyId,
        String supplierCompanyName, String currencyCode, String currencyName, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one raw material resolved for one site (MP-690, MP-733): everything the formula grid shows about
 * it except its INCI list, CAS numbers, functions and main origins, which come from separate batched queries.
 *
 * @param rawMaterialId the raw material id
 * @param commercialName the commercial name
 * @param rawMaterialSiteCode the RAW MATERIAL's code at the site, {@code null} when it has no association there
 * @param supplierName the site's supplier company, else the material's supplier reference, else {@code null}
 * @param internalStatusCode the internal status code, {@code null} when none
 * @param internalStatusColorCode the internal status colour, {@code null} when none
 * @param pricePerUnit the price at the site, {@code null} when none
 * @param currencyCode the price's currency, {@code null} when none
 * @param unitCode the price's unit code, {@code null} when none
 * @param manufacturerName the material's manufacturer company name, {@code null} when it has no manufacturer
 * @param manufacturerSiteName the manufacturer site's name, else its city, else {@code null} (also when no site)
 * @since 1.0
 */
public record RawMaterialSiteDataRow(UUID rawMaterialId, String commercialName, String rawMaterialSiteCode,
        String supplierName, String internalStatusCode, String internalStatusColorCode, BigDecimal pricePerUnit,
        String currencyCode, String unitCode, String manufacturerName, String manufacturerSiteName) {
}

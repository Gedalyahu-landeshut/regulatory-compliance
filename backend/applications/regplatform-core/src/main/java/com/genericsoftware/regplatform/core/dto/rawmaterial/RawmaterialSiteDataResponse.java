package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Everything the formula composition grid shows about one raw material, resolved for ONE industrial site (MP-690
 * AC7/AC9/AC17). Served by {@code POST /v1/raw-materials/site-data} and, per result, by
 * {@code GET /v1/raw-materials/formula-candidates}.
 *
 * <p>
 * {@code rawMaterialSiteCode} is the RAW MATERIAL's code at the site ({@code rawmaterial_site.rawmaterial_code}), not
 * the site's own code; {@code null} means "no code for this site" (AC9), in which case the price, currency and unit are
 * {@code null} too. {@code inci} is the material's ACTIVE composition - every ingredient and every allergen,
 * {@code includeInMainIngredients} ignored, most concentrated first - and is empty, never {@code null}, when there is
 * no ACTIVE composition or it has no entry (AC19).
 *
 * <p>
 * The manufacturer, functions and origins (MP-733) are global per material - they do not depend on the site.
 * {@code functions} lists the Function Inventory entries of the substances of that same ACTIVE composition, each name
 * once: substances are walked in {@code inci} order (most concentrated first), each substance's entries by name, and
 * the first occurrence of a name wins. {@code origins} follows the material's main-origin display order.
 * {@code functions} and {@code origins} are empty, never {@code null}, when there is nothing to show.
 *
 * @param rawMaterialId the raw material id
 * @param commercialName the commercial name
 * @param rawMaterialSiteCode the raw material's code at the site, {@code null} when it has none there
 * @param compositionKnown whether the server knows the composition; always {@code true} for a real raw material
 * @param inci the aggregated ACTIVE composition, sorted by concentration descending
 * @param supplierName the site's supplier company, else the material's supplier reference, else {@code null}
 * @param casNumber the distinct CAS numbers of the ACTIVE composition's substances, most concentrated substance first,
 * comma-separated; {@code null} when none
 * @param internalStatusCode the internal status code, {@code null} when none
 * @param internalStatusColorCode the internal status's hex colour, {@code null} when none
 * @param pricePerUnit the price at the site, {@code null} when none
 * @param currencyCode the price's currency, {@code null} when none
 * @param unitCode the price's unit code, {@code null} when none
 * @param manufacturerName the material's manufacturer company name, {@code null} when it has no manufacturer
 * @param manufacturerSiteName the manufacturer site's name, else that site's city; {@code null} when the manufacturer
 * has no site or there is no manufacturer
 * @param functions the distinct Function Inventory names of the ACTIVE composition's substances, in the order above;
 * empty when none
 * @param origins the material's main origins with their share, in display order; empty when none
 * @since 1.0
 */
public record RawmaterialSiteDataResponse(UUID rawMaterialId, String commercialName, String rawMaterialSiteCode,
        boolean compositionKnown, List<InciEntryResponse> inci, String supplierName, String casNumber,
        String internalStatusCode, String internalStatusColorCode, BigDecimal pricePerUnit, String currencyCode,
        String unitCode, String manufacturerName, String manufacturerSiteName, List<String> functions,
        List<RawMaterialOriginShareResponse> origins) {
}

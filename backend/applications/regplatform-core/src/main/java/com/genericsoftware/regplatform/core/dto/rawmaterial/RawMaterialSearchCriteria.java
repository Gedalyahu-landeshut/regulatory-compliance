package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Search criteria for raw material filtering.
 *
 * <p>
 * Supports multiple search modes:
 * <ul>
 * <li><strong>Basic filters</strong>: commercial name, site code, supplier code, internal status code, raw material
 * code</li>
 * <li><strong>Global search</strong>: searches across multiple fields (commercial name, INCI, CAS, description)</li>
 * <li><strong>Advanced filters</strong>: chemical category, product type, launch date range</li>
 * <li><strong>Quick presets</strong>: active, natural, recent, cosmetic, high-score</li>
 * </ul>
 *
 * <p>
 * All text filters support partial matching (case-insensitive).
 *
 * @param commercialName the commercial name for search (partial match supported)
 * @param siteCode the site code for filtering (partial match supported)
 * @param supplierCode the supplier code for filtering (partial match supported)
 * @param internalStatusCode the internal status code for filtering (partial match supported)
 * @param rawMaterialCode the site-specific raw material code for filtering (partial match supported)
 * @param preset the preset filter name (active, natural, recent, cosmetic, high-score)
 * @param globalSearch the global search term (searches across multiple fields)
 * @param chemicalCategoryId the chemical category ID for filtering
 * @param productTypeId the product type ID for filtering
 * @param launchDateFrom the start date for launch date range filter
 * @param launchDateTo the end date for launch date range filter
 * @since 1.0
 */
public record RawMaterialSearchCriteria(Optional<String> commercialName, Optional<String> siteCode,
        Optional<String> supplierCode, Optional<String> internalStatusCode, Optional<String> rawMaterialCode,
        Optional<String> preset, Optional<String> globalSearch, Optional<Long> chemicalCategoryId,
        Optional<Long> productTypeId, Optional<LocalDate> launchDateFrom, Optional<LocalDate> launchDateTo) {

    /**
     * Creates a search criteria for global search.
     *
     * <p>
     * Global search searches across multiple fields: commercial name, INCI, CAS, description, details of origins, and
     * manufacturing process.
     *
     * @param query the search query
     * @return a search criteria with global search enabled
     */
    public static RawMaterialSearchCriteria globalSearch(String query) {
        return new RawMaterialSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.of(query), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
    }

    /**
     * Creates a search criteria for preset filter.
     *
     * <p>
     * Available presets:
     * <ul>
     * <li><strong>active</strong>: Recently launched materials (last 6 months)</li>
     * <li><strong>natural</strong>: Materials with natural origin</li>
     * <li><strong>recent</strong>: Materials launched in last 6 months</li>
     * <li><strong>cosmetic</strong>: Cosmetic grade materials</li>
     * <li><strong>high-score</strong>: Materials with high health score</li>
     * </ul>
     *
     * @param preset the preset name
     * @return a search criteria with preset filter enabled
     */
    public static RawMaterialSearchCriteria preset(String preset) {
        return new RawMaterialSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(preset), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
    }
}

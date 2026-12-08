package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginShareResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionInciRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginShareRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSiteDataRow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Static utility mapper assembling {@link RawmaterialSiteDataResponse} from batch-loaded projections (MP-690, MP-733).
 *
 * <p>
 * Pure in-memory assembly: every input was loaded by one query for the whole set of materials, so nothing here touches
 * the database.
 *
 * @since 1.0
 */
public final class RawmaterialSiteDataMapper {

    /** {@code namesByType} key of the US INCI name; every other key is a substance alias type id. */
    public static final String US_NAME_KEY = "US";

    /** A real raw material's composition is always known to the server (AC19's "unknown" state is client-only). */
    private static final boolean COMPOSITION_KNOWN = true;

    private RawmaterialSiteDataMapper() {
    }

    /**
     * Builds the response for one raw material.
     *
     * @param row the material's site-resolved projection
     * @param inci the material's INCI entries, already sorted
     * @param casNumber the material's CAS numbers, comma-separated, or {@code null}
     * @param functions the material's distinct function names, already ordered
     * @param origins the material's main origins, already in display order
     * @return the response
     */
    public static RawmaterialSiteDataResponse toResponse(RawMaterialSiteDataRow row, List<InciEntryResponse> inci,
            String casNumber, List<String> functions, List<RawMaterialOriginShareRow> origins) {
        return new RawmaterialSiteDataResponse(row.rawMaterialId(), row.commercialName(), row.rawMaterialSiteCode(),
                COMPOSITION_KNOWN, inci, row.supplierName(), casNumber, row.internalStatusCode(),
                row.internalStatusColorCode(), row.pricePerUnit(), row.currencyCode(), row.unitCode(),
                row.manufacturerName(), row.manufacturerSiteName(), functions,
                origins.stream().map(RawmaterialSiteDataMapper::toOriginShare).toList());
    }

    /**
     * Builds one main-origin share.
     *
     * @param row the origin projection
     * @return the origin share
     */
    public static RawMaterialOriginShareResponse toOriginShare(RawMaterialOriginShareRow row) {
        return new RawMaterialOriginShareResponse(row.name(), row.percentage());
    }

    /**
     * Builds one INCI entry: the EU name, plus the US name under {@link #US_NAME_KEY} and the substance's alias names
     * under their alias-type ids. Blank names are omitted.
     *
     * @param row the composition entry
     * @param aliasNames the substance's alias names by alias-type id
     * @return the INCI entry
     */
    public static InciEntryResponse toInciEntry(CompositionInciRow row, Map<String, String> aliasNames) {
        Map<String, String> namesByType = new LinkedHashMap<>();
        if (row.usName() != null && !row.usName().isBlank()) {
            namesByType.put(US_NAME_KEY, row.usName());
        }
        namesByType.putAll(aliasNames);
        return new InciEntryResponse(row.substanceId(), row.euName(), namesByType, row.percentageUsed());
    }
}

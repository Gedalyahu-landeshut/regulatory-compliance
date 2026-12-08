package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for resolving a set of raw materials at one site (MP-690) - the whole material set of a formula grid in
 * one call.
 *
 * @param rawMaterialIds the raw materials; at most {@value #MAX_RAW_MATERIAL_IDS}, unknown ids are skipped
 * @param siteId the industrial site
 * @since 1.0
 */
public record RawmaterialSiteDataRequest(
        @NotNull(message = "{validation.raw.material.site.data.ids.required}") @Size(max = MAX_RAW_MATERIAL_IDS,
                message = "{validation.raw.material.site.data.ids.size}") List<UUID> rawMaterialIds,
        @NotNull(message = "{validation.raw.material.site.data.site.id.required}") UUID siteId) {

    /** Upper bound of the id list, keeping the {@code IN} clause far below the driver's parameter limit. */
    public static final int MAX_RAW_MATERIAL_IDS = 1000;
}

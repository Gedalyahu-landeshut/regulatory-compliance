package com.genericsoftware.regplatform.core.mapper.company;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.company.CompanyRawMaterialResponse;

/**
 * Mapper for converting {@link RawMaterial} entities (plus resolved denormalized names) into
 * {@link CompanyRawMaterialResponse} DTOs for a company's "where used" list.
 *
 * @since 1.0
 */
public final class CompanyRawMaterialMapper {

    private CompanyRawMaterialMapper() {
    }

    /**
     * Builds a {@link CompanyRawMaterialResponse} from a raw material and its already-resolved denormalized names.
     *
     * @param rawMaterial the raw material entity
     * @param manufacturerName the resolved manufacturer company name, or {@code null}
     * @param supplierName the resolved supplier company name for this row's site, or {@code null}
     * @param siteName the resolved site name for this row, or {@code null}
     * @param rawMaterialCode the site-specific raw material code for this row's site, or {@code null}
     * @param productTypeName the resolved product type name, or {@code null}
     * @return the response DTO
     */
    public static CompanyRawMaterialResponse toResponse(RawMaterial rawMaterial, String manufacturerName,
            String supplierName, String siteName, String rawMaterialCode, String productTypeName) {
        return new CompanyRawMaterialResponse(rawMaterial.getId(), rawMaterial.getCommercialName(), manufacturerName,
                supplierName, siteName, rawMaterialCode, productTypeName, rawMaterial.getCreatedDate(),
                rawMaterial.getModifiedDate(), rawMaterial.getCreatedBy(), rawMaterial.getModifiedBy());
    }
}

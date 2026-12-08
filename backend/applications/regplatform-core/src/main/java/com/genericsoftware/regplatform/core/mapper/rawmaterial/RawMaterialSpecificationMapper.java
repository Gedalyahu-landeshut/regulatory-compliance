package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionSummaryResponse;

import java.util.List;

/**
 * Static utility mapper for specification version and row entities.
 *
 * @since 4.2
 */
public final class RawMaterialSpecificationMapper {

    private RawMaterialSpecificationMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a version entity to a lightweight summary response.
     *
     * @param version the version entity
     * @return the summary DTO
     */
    public static SpecVersionSummaryResponse toSummaryResponse(RawMaterialSpecificationVersion version) {
        return new SpecVersionSummaryResponse(version.getId(), version.getVersionNumber(), version.getRows().size(),
                version.getCreatedDate(), version.getModifiedDate(), version.getCreatedBy(), version.getModifiedBy());
    }

    /**
     * Converts a version entity to a full response including all rows.
     *
     * @param version the version entity
     * @return the full version DTO
     */
    public static SpecVersionResponse toFullResponse(RawMaterialSpecificationVersion version) {
        List<SpecRowResponse> rows =
                version.getRows().stream().map(RawMaterialSpecificationMapper::toRowResponse).toList();

        return new SpecVersionResponse(version.getId(), version.getVersionNumber(), rows, version.getCreatedDate(),
                version.getModifiedDate(), version.getCreatedBy(), version.getModifiedBy());
    }

    /**
     * Converts a row entity to a response DTO.
     *
     * @param row the row entity
     * @return the row DTO
     */
    public static SpecRowResponse toRowResponse(RawMaterialSpecificationRow row) {
        Unit unit = row.getUnit();
        List<String> controlledValues =
                row.getControlledValues().stream().map(SpecRowControlledValue::getValue).toList();

        return new SpecRowResponse(row.getId(), row.getAnalysisDefinition().getId(),
                row.getAnalysisDefinition().getName(), row.getType(), row.getTextValue(), row.getNumericValue(),
                row.getMinValue(), row.getMaxValue(), row.getReferenceMethod(), row.getMethod(), row.getComment(),
                unit != null ? unit.getId() : null, unit != null ? unit.getCode() : null, controlledValues,
                row.getCreatedDate(), row.getModifiedDate(), row.getCreatedBy(), row.getModifiedBy());
    }
}

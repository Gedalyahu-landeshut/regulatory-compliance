package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowControlledValue;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysis;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysisRow;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowResponse;

import java.util.Comparator;
import java.util.List;

/**
 * Static utility mapper for {@link RawmaterialBatchAnalysis} and its result rows (MP-689).
 *
 * <p>
 * {@link #toResponse(RawmaterialBatchAnalysis)} reads the analysis type, the parameter name and the unit code through
 * lazy associations, so callers must map inside an open transaction. It also imposes the row order, rather than leaving
 * it to each caller: a child collection has no inherent order, so an unordered read would shuffle the parameter list
 * between requests.
 *
 * @see com.genericsoftware.regplatform.core.service.rawmaterial.BatchAnalysisService
 * @since 4.5
 */
public final class BatchAnalysisMapper {

    /**
     * Specified parameters first, then alphabetically by parameter name — the design's {@code ORDER BY specified DESC,
     * analysis_definition.name}. The grouping is the only ordering information the approved mock actually conveys, and
     * unlike the mock's array order this one is stable across reads.
     */
    private static final Comparator<RawmaterialBatchAnalysisRow> ROW_ORDER =
            Comparator.comparing((RawmaterialBatchAnalysisRow row) -> !Boolean.TRUE.equals(row.getSpecified()))
                    .thenComparing(row -> row.getAnalysisDefinition().getName(), String.CASE_INSENSITIVE_ORDER);

    private BatchAnalysisMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps an analysis and every one of its rows to the response DTO.
     *
     * @param entity the analysis, loaded within an open transaction
     * @return the response DTO, with rows ordered specified-first then by parameter name
     */
    public static BatchAnalysisResponse toResponse(RawmaterialBatchAnalysis entity) {
        BatchAnalysisType type = entity.getAnalysisType();
        List<BatchAnalysisRowResponse> rows =
                entity.getRows().stream().sorted(ROW_ORDER).map(BatchAnalysisMapper::toRowResponse).toList();

        return new BatchAnalysisResponse(entity.getId(), entity.getBatch().getId(), entity.getAnalysisDate(),
                entity.getPerformedBy(), type != null ? type.getCode() : null, type != null ? type.getLabel() : null,
                entity.getSpecVersion() != null ? entity.getSpecVersion().getId() : null, entity.getSpecVersionNumber(),
                entity.getVerdict(), entity.getCancelled(), entity.getCancellationReason(), rows,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a list of analyses to their response DTOs, preserving the caller's order.
     *
     * @param entities the analyses
     * @return the response DTOs
     */
    public static List<BatchAnalysisResponse> toResponseList(List<RawmaterialBatchAnalysis> entities) {
        return entities.stream().map(BatchAnalysisMapper::toResponse).toList();
    }

    /**
     * Maps one result row to its response DTO, projecting the parameter name and unit code through the associations
     * that are deliberately not snapshotted — a rename of either should propagate to existing analyses.
     *
     * @param row the result row
     * @return the row response DTO
     */
    public static BatchAnalysisRowResponse toRowResponse(RawmaterialBatchAnalysisRow row) {
        Unit unit = row.getUnit();
        List<String> controlledValues =
                row.getControlledValues().stream().map(BatchAnalysisRowControlledValue::getValue).sorted().toList();

        return new BatchAnalysisRowResponse(row.getId(), row.getAnalysisDefinition().getId(),
                row.getAnalysisDefinition().getName(), row.getResultType(), row.getSpecified(), row.getSpecTextValue(),
                row.getSpecNumericValue(), row.getSpecMinValue(), row.getSpecMaxValue(), controlledValues,
                unit != null ? unit.getId() : null, unit != null ? unit.getCode() : null, row.getNumericValue(),
                row.getTextValue(), row.getManualVerdict(), row.getComment(), row.getVerdict(), row.getCreatedDate(),
                row.getModifiedDate(), row.getCreatedBy(), row.getModifiedBy());
    }
}

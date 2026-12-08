package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisManualVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowVerdict;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for one measured parameter of a batch analysis (MP-689).
 *
 * <p>
 * Carries both halves of the record: the criterion the parameter was judged against, snapshotted from the pinned
 * specification version at record time ({@code spec*}, {@code unitCode}, {@code specControlledValues}), and the
 * measured result. That is what makes {@code verdict} reproducible from this row alone, with no join back to a
 * specification whose rows stay editable.
 *
 * <p>
 * {@code verdict} is {@code null} for "Awaiting result" — the parameter is specified but has not been measured yet —
 * which is deliberately not a constant of {@link BatchAnalysisRowVerdict}. An unspecified parameter (added by hand,
 * absent from the pinned version) is always {@code NOT_APPLICABLE} and carries no criterion.
 *
 * @since 4.5
 */
public record BatchAnalysisRowResponse(UUID id, UUID analysisDefinitionId, String analysisDefinitionName,
        AnalysisResultType resultType, Boolean specified, String specTextValue, BigDecimal specNumericValue,
        BigDecimal specMinValue, BigDecimal specMaxValue, List<String> specControlledValues, UUID unitId,
        String unitCode, BigDecimal numericValue, String textValue, BatchAnalysisManualVerdict manualVerdict,
        String comment, BatchAnalysisRowVerdict verdict, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}

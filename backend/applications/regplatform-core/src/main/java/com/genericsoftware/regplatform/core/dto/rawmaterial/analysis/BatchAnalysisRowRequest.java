package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisManualVerdict;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One measured parameter on the write path of a batch analysis (MP-689).
 *
 * <p>
 * <strong>This carries results only.</strong> The request deliberately does not repeat the specification snapshot
 * ({@code specTextValue} / {@code specNumericValue} / {@code specMinValue} / {@code specMaxValue} /
 * {@code specControlledValues} / {@code unitCode}), nor {@code resultType}, {@code specified} or {@code verdict}: the
 * server derives all of them from the analysis's pinned specification version and would ignore client-supplied values
 * anyway. A client that could send its own limits could pin an analysis to criteria the specification never contained,
 * which is precisely the durability the snapshot exists to provide (design §12.4). Those fields stay on
 * {@link BatchAnalysisRowResponse}, because a verdict must remain reproducible from the row alone.
 *
 * <p>
 * A parameter the pinned version does not carry is still accepted: it is recorded as an <em>unspecified</em> row, which
 * carries no criterion and is always {@code NOT_APPLICABLE}, so no value it is given can move the analysis verdict.
 *
 * <p>
 * The measured fields are normalised against the <em>stamped</em> result type before insert, so submitting a
 * {@code textValue} for a parameter the pinned version stamps {@code NUMERIC} is not an error — the value is dropped.
 * This is ordinary use: switching an in-progress analysis to another specification version carries entered values
 * across while the stamped type legitimately differs between versions.
 *
 * @param analysisDefinitionId the parameter being reported; required
 * @param numericValue the measured value, kept only when the stamped result type is {@code NUMERIC}
 * @param textValue the measured text, kept only when the stamped result type is not {@code NUMERIC}
 * @param manualVerdict the hand-set pass/fail, kept only when the stamped result type is {@code TEXT_FREE}
 * @param comment free prose about this measurement
 * @since 4.5
 */
public record BatchAnalysisRowRequest(
        @NotNull(message = "{validation.batch.analysis.row.analysis.definition.required}") UUID analysisDefinitionId,
        BigDecimal numericValue,
        @Size(max = 500, message = "{validation.batch.analysis.row.text.value.size}") String textValue,
        BatchAnalysisManualVerdict manualVerdict, String comment) {
}

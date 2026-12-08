package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisManualVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysis;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysisRow;

import java.math.BigDecimal;
import java.util.List;

/**
 * The MP-689 quality-control verdict rules: is this parameter a Pass, and is this analysis Conforming?
 *
 * <p>
 * A line-for-line transcription of {@code frontend/src/domains/raw-materials/lib/batch-analysis-verdict.ts}, which the
 * approved design (§6) makes the single specification of these rules. The frontend has no test harness, so the tests
 * beside this class — one named case per branch, per the design's §13 — are the first point at which the rules are
 * executable at all. Any branch whose Java behaviour has to differ from that table is a spec change, not an
 * implementation detail.
 *
 * <p>
 * Three transcription notes, because the JavaScript idioms do not map one-to-one:
 * <ul>
 * <li>JS {@code !row.specTextValue} is truthy-negation, so it is true for {@code null} <em>and</em> for the empty
 * string — but not for {@code " "}. The Java guard is therefore {@code == null || isEmpty()}, deliberately not
 * {@code isBlank()}.</li>
 * <li>JS {@code row.textValue?.trim()} is the "has a result been recorded?" test on both text branches, so a
 * whitespace-only result counts as no result.</li>
 * <li>Numeric comparison uses {@link BigDecimal#compareTo(BigDecimal)}, never {@code equals}: a pinned limit arrives
 * from {@code numeric(20,6)} at scale 6 while a request value of {@code 2500} parses at scale 0, and {@code equals} is
 * scale-sensitive — it would fail AC3's Pass case.</li>
 * </ul>
 *
 * <p>
 * Example:
 *
 * <pre>
 * row.setVerdict(BatchAnalysisVerdictCalculator.computeRowVerdict(row));
 * analysis.setVerdict(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(rows));
 * </pre>
 *
 * @see BatchAnalysisService
 * @since 4.5
 */
public final class BatchAnalysisVerdictCalculator {

    private BatchAnalysisVerdictCalculator() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * The verdict of one parameter, or {@code null} when the parameter is specified but has not been measured yet
     * ("Awaiting result").
     *
     * <p>
     * A parameter that is not in the pinned specification version is always
     * {@link BatchAnalysisRowVerdict#NOT_APPLICABLE}, whatever value it is given — it can never make an analysis
     * non-conforming (AC6).
     *
     * @param row the result row, carrying both its pinned criterion snapshot and its measured value
     * @return the row's verdict, or {@code null} when it is still awaiting a result
     */
    public static BatchAnalysisRowVerdict computeRowVerdict(RawmaterialBatchAnalysisRow row) {
        if (!Boolean.TRUE.equals(row.getSpecified())) {
            return BatchAnalysisRowVerdict.NOT_APPLICABLE;
        }

        return switch (row.getResultType()) {
            case NUMERIC -> numericVerdict(row);
            case TEXT_CONTROLLED -> textControlledVerdict(row);
            case TEXT_FREE -> textFreeVerdict(row);
        };
    }

    /**
     * The verdict of the whole analysis, derived from every one of its rows.
     *
     * <p>
     * The four rules are applied in this order, and the order is load-bearing:
     * <ol>
     * <li>any specified row unresolved → {@link BatchAnalysisVerdict#INCOMPLETE} — Incomplete outranks Non-conforming,
     * so an analysis with a failure <em>and</em> a missing measurement stays editable rather than freezing on a partial
     * picture;</li>
     * <li>else any specified row {@code FAIL} → {@link BatchAnalysisVerdict#NON_CONFORMING};</li>
     * <li>else at least one specified row resolved to {@code PASS} or {@code FAIL} →
     * {@link BatchAnalysisVerdict#CONFORMING};</li>
     * <li>else {@link BatchAnalysisVerdict#INCOMPLETE}.</li>
     * </ol>
     *
     * <p>
     * Rule 4 is not an edge case, and writing rule 3 as "else CONFORMING" would reintroduce the hole it exists to
     * close: a specification version with zero rows is the state every V1 starts in, and a specified row carrying no
     * comparable criterion resolves {@code NOT_APPLICABLE}. Without rule 4 an analysis that measured nothing would be
     * stored Conforming, frozen read-only on the spot, and offered as grounds to release a quarantined lot.
     *
     * @param rows every row of the analysis, specified and unspecified alike
     * @return the analysis-level verdict, never {@code null}
     */
    public static BatchAnalysisVerdict computeAnalysisVerdict(List<RawmaterialBatchAnalysisRow> rows) {
        List<BatchAnalysisRowVerdict> verdicts = rows.stream().filter(row -> Boolean.TRUE.equals(row.getSpecified()))
                .map(BatchAnalysisVerdictCalculator::computeRowVerdict).toList();

        if (verdicts.stream().anyMatch(verdict -> verdict == null)) {
            return BatchAnalysisVerdict.INCOMPLETE;
        }
        if (verdicts.contains(BatchAnalysisRowVerdict.FAIL)) {
            return BatchAnalysisVerdict.NON_CONFORMING;
        }
        boolean anyJudged = verdicts.stream().anyMatch(
                verdict -> verdict == BatchAnalysisRowVerdict.PASS || verdict == BatchAnalysisRowVerdict.FAIL);
        return anyJudged ? BatchAnalysisVerdict.CONFORMING : BatchAnalysisVerdict.INCOMPLETE;
    }

    /**
     * Whether an analysis is frozen: it carries a settled Conforming / Non-conforming verdict, so its evidence is
     * read-only. It can still be cancelled, with a mandatory reason.
     *
     * @param analysis the analysis
     * @return {@code true} when the analysis is neither cancelled nor Incomplete
     */
    public static boolean isFrozen(RawmaterialBatchAnalysis analysis) {
        return !Boolean.TRUE.equals(analysis.getCancelled())
                && analysis.getVerdict() != BatchAnalysisVerdict.INCOMPLETE;
    }

    private static BatchAnalysisRowVerdict numericVerdict(RawmaterialBatchAnalysisRow row) {
        BigDecimal value = row.getNumericValue();
        if (value == null) {
            return null;
        }
        if (row.getSpecNumericValue() != null) {
            return value.compareTo(row.getSpecNumericValue()) == 0 ? BatchAnalysisRowVerdict.PASS
                    : BatchAnalysisRowVerdict.FAIL;
        }
        if (row.getSpecMinValue() == null && row.getSpecMaxValue() == null) {
            // Specified, but the pinned criterion carries nothing comparable — there is nothing to fail against.
            return BatchAnalysisRowVerdict.NOT_APPLICABLE;
        }
        boolean aboveMin = row.getSpecMinValue() == null || value.compareTo(row.getSpecMinValue()) >= 0;
        boolean belowMax = row.getSpecMaxValue() == null || value.compareTo(row.getSpecMaxValue()) <= 0;
        return aboveMin && belowMax ? BatchAnalysisRowVerdict.PASS : BatchAnalysisRowVerdict.FAIL;
    }

    private static BatchAnalysisRowVerdict textControlledVerdict(RawmaterialBatchAnalysisRow row) {
        String value = trimmedOrEmpty(row.getTextValue());
        if (value.isEmpty()) {
            return null;
        }
        // An equality check over the row's own pinned vocabulary — an enum match, not free-text matching.
        if (row.getSpecTextValue() == null || row.getSpecTextValue().isEmpty()) {
            return BatchAnalysisRowVerdict.NOT_APPLICABLE;
        }
        return value.equals(row.getSpecTextValue()) ? BatchAnalysisRowVerdict.PASS : BatchAnalysisRowVerdict.FAIL;
    }

    private static BatchAnalysisRowVerdict textFreeVerdict(RawmaterialBatchAnalysisRow row) {
        // The only manually judged type: the user picks Pass or Fail, and no comparison is ever performed between the
        // entered text and the expected text (AC4). The manual verdict counts only once a result has actually been
        // recorded, so a Pass on an empty cell can never make the analysis conforming.
        if (trimmedOrEmpty(row.getTextValue()).isEmpty()) {
            return null;
        }
        return toRowVerdict(row.getManualVerdict());
    }

    private static BatchAnalysisRowVerdict toRowVerdict(BatchAnalysisManualVerdict manualVerdict) {
        if (manualVerdict == null) {
            return null;
        }
        return manualVerdict == BatchAnalysisManualVerdict.PASS ? BatchAnalysisRowVerdict.PASS
                : BatchAnalysisRowVerdict.FAIL;
    }

    private static String trimmedOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}

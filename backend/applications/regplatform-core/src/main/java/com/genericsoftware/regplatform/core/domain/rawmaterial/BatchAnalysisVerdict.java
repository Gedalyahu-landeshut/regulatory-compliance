package com.genericsoftware.regplatform.core.domain.rawmaterial;

/**
 * Overall verdict of a {@link RawmaterialBatchAnalysis} (MP-689).
 *
 * <p>
 * Derived server-side by {@code BatchAnalysisService} from every row of the analysis and stored on
 * {@code rawmaterial_batch_analysis.verdict}; the read side renders the stored value rather than recomputing it, so the
 * per-row verdicts, the failed count and this value are always one single evaluation of the QC rules.
 * </p>
 *
 * <p>
 * Deliberately a Java enum rather than reference data, unlike {@link BatchAnalysisType}: every constant is
 * <em>produced</em> by a branch of the verdict computation, so an admin-added fourth value would be one nothing can
 * ever write and nothing knows how to render. The set is mirrored by the {@code chk_rm_batch_analysis_verdict} CHECK
 * constraint, so adding or removing a constant requires a migration that updates that constraint.
 * </p>
 *
 * @since 4.5
 */
public enum BatchAnalysisVerdict {

    /** Every specified parameter has a result and none failed. */
    CONFORMING,

    /** At least one specified parameter failed its criterion. */
    NON_CONFORMING,

    /** At least one specified parameter is still awaiting its result, and none has failed. */
    INCOMPLETE
}

package com.genericsoftware.regplatform.core.domain.rawmaterial;

/**
 * Verdict of one measured parameter within an analysis (MP-689).
 *
 * <p>
 * Stored on {@code rawmaterial_batch_analysis_row.verdict}, which is <strong>nullable</strong>: a {@code null} verdict
 * means "awaiting result" — the parameter is specified but has not been measured yet — and is deliberately not a
 * constant of this enum. The set is mirrored by the {@code chk_rm_batch_analysis_row_verdict} CHECK constraint.
 * </p>
 *
 * @since 4.5
 */
public enum BatchAnalysisRowVerdict {

    /** The measured result satisfies the pinned criterion. */
    PASS,

    /** The measured result violates the pinned criterion. */
    FAIL,

    /**
     * The parameter carries no comparable criterion, so it can never move the analysis verdict. Always the verdict of
     * an unspecified row (one added via "+ Add parameter"), which {@code chk_rm_batch_analysis_row_unspecified}
     * enforces at the database layer.
     */
    NOT_APPLICABLE
}

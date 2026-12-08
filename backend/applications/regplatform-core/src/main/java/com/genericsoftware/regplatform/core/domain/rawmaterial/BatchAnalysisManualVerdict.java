package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;

/**
 * The pass/fail judgement a user sets by hand on a {@code TEXT_FREE} result row (MP-689).
 *
 * <p>
 * {@link AnalysisResultType#TEXT_FREE} is the only manually judged result type — free text cannot be string-compared
 * against an expected value, so a human decides. {@code NUMERIC} and {@code TEXT_CONTROLLED} rows are judged by the
 * rules engine and must leave {@code manual_verdict} null, which {@code chk_rm_batch_analysis_row_manual_verdict}
 * enforces at the database layer.
 * </p>
 *
 * <p>
 * Kept separate from {@link BatchAnalysisRowVerdict} rather than reusing it: {@code NOT_APPLICABLE} is a derived
 * outcome and is not a value a user may choose, and the CHECK constraint restricts this column to exactly these two
 * constants.
 * </p>
 *
 * @since 4.5
 */
public enum BatchAnalysisManualVerdict {

    /** The user judged the free-text result acceptable. */
    PASS,

    /** The user judged the free-text result unacceptable. */
    FAIL
}

package com.genericsoftware.regplatform.core.domain.formula;

/**
 * Where a "Not included" ingredient disappears (MP-691). Exactly two positions, fixed by the code.
 *
 * <p>
 * The question is only asked on a formula that is itself a pre-mix (AC11): an ingredient either disappears at the
 * pre-mix level, or only in the final formula. There is no third position, because a pre-mix line has exactly two ends
 * - which is why this is a code-fixed set rather than reference data.
 *
 * <p>
 * Stored as the constant's NAME ({@code @Enumerated(EnumType.STRING)}) in
 * {@code formula_phase_line.not_included_level VARCHAR(20)}, whose closed set is also kept by
 * {@code chk_formula_phase_line_not_included_level} (MP-691). <strong>Adding or renaming a constant here needs a
 * migration updating that CHECK constraint.</strong>
 *
 * @see FormulaPhaseLine#getNotIncludedLevel()
 * @since 1.0
 */
public enum NotIncludedLevel {

    /** The ingredient is excluded at the level of this pre-mix. */
    THIS_PREMIX,

    /** The ingredient is excluded only in the final formula that uses this pre-mix. */
    FINAL_FORMULA
}

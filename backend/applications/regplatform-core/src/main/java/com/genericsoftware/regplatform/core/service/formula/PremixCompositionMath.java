package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.repository.formula.PremixLineShareRow;

import java.math.BigDecimal;
import java.util.List;

/**
 * The share arithmetic of a pre-mix's own composition (MP-691, design section 2.1 cases 1 and 2).
 *
 * <p>
 * It is a class of its own because TWO reads need the same figures and must not disagree: the ingredient search serves
 * a pre-mix's {@code premixTotalPercent}, and the pre-mix tree serves each node's {@code percentInPremix} plus the
 * tree's own {@code totalPercent}. Both are built from the same {@code S}, so the nodes' shares can never contradict
 * the total printed beside them.
 *
 * <p>
 * Write {@code S} for the sum of the FILLED, non-QSP lines' percentages, counting a line with no percentage typed as
 * {@code 0}. The rules, each of which exists because a column is legitimately {@code NULL}:
 *
 * <pre>
 * filled, non-QSP, percentage typed   -&gt; that percentage
 * filled, non-QSP, percentage NULL    -&gt; 0, so the detail row renders 0.00 % instead of nothing
 * filled QSP line                     -&gt; 100 - S, NOT floored: an over-filled pre-mix gives a negative
 *                                        share, exactly as the grid's own summary allows
 * empty line (neither reference)      -&gt; no node and no percentage; it is not an ingredient,
 *                                        including when it carries the QSP flag
 * total                               -&gt; S, plus 100 - S when the pre-mix has a FILLED QSP line
 * </pre>
 *
 * <p>
 * So an empty pre-mix reads {@code 0} rather than {@code null}, and a pre-mix completed by a QSP line reads exactly
 * {@code 100} and correctly raises no "total is not 100 %" warning. "As entered" means nothing is rescaled; it does not
 * mean a derived QSP share is dropped.
 *
 * @see PremixLineShareRow
 * @since 1.0
 */
final class PremixCompositionMath {

    /** The total a QSP line completes its pre-mix up to. */
    static final BigDecimal COMPLETE_TOTAL = new BigDecimal("100");

    private PremixCompositionMath() {
    }

    /**
     * The sum of the filled, non-QSP lines' percentages, counting an untyped percentage as {@code 0}.
     *
     * @param filledLines the pre-mix's FILLED lines; empty lines must already be excluded
     * @return the sum, {@code 0} when there is no such line
     */
    static BigDecimal sumOfTypedShares(List<PremixLineShareRow> filledLines) {
        return filledLines.stream().filter(row -> !Boolean.TRUE.equals(row.isQsp()))
                .map(row -> row.percentage() == null ? BigDecimal.ZERO : row.percentage())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Whether the pre-mix has a FILLED QSP line, i.e. one whose derived share is a real ingredient.
     *
     * @param filledLines the pre-mix's FILLED lines; empty lines must already be excluded
     * @return true when one of them is the formula's QSP line
     */
    static boolean hasFilledQspLine(List<PremixLineShareRow> filledLines) {
        return filledLines.stream().anyMatch(row -> Boolean.TRUE.equals(row.isQsp()));
    }

    /**
     * The pre-mix's own total, AS ENTERED - never normalised to 100 (AC5).
     *
     * <p>
     * The rule is "{@code S}, plus {@code 100 - S} when the pre-mix has a filled QSP line"; the two terms cancel, so a
     * pre-mix completed by a QSP line reads exactly {@link #COMPLETE_TOTAL} however its other lines are typed. That
     * cancellation is the point of the rule rather than a shortcut taken here: it is what makes the QSP case raise no
     * "total is not 100 %" warning.
     *
     * @param filledLines the pre-mix's FILLED lines; empty lines must already be excluded
     * @return {@code S}, or exactly {@code 100} when a filled QSP line completes the pre-mix
     */
    static BigDecimal totalPercent(List<PremixLineShareRow> filledLines) {
        return hasFilledQspLine(filledLines) ? COMPLETE_TOTAL : sumOfTypedShares(filledLines);
    }

    /**
     * One line's effective share inside its own pre-mix.
     *
     * @param isQsp whether the line is its formula's QSP line
     * @param percentage the typed percentage, {@code null} when none was typed
     * @param sumOfTypedShares {@code S} for that pre-mix, from {@link #sumOfTypedShares(List)}
     * @return the typed percentage or {@code 0} for an ordinary line, {@code 100 - S} for the QSP line
     */
    static BigDecimal effectiveShare(Boolean isQsp, BigDecimal percentage, BigDecimal sumOfTypedShares) {
        if (Boolean.TRUE.equals(isQsp)) {
            return COMPLETE_TOTAL.subtract(sumOfTypedShares);
        }
        return percentage == null ? BigDecimal.ZERO : percentage;
    }
}

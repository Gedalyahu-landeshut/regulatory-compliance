package com.genericsoftware.regplatform.core.service.rawmaterial;

/**
 * Decides whether a raw material's internal status allows it into a formula composition (MP-690 AC2, MP-706).
 *
 * <p>
 * The rule reads the admin-set {@code usableInFormula} flag of the internal status reference data - never the status's
 * code, which an administrator can rename. A raw material with no internal status is not eligible.
 *
 * <p>
 * Used by the formula-line write ({@code FormulaCompositionService}). The formula-candidate search applies the same
 * rule in its query ({@code RawMaterialRepository#findFormulaCandidates}: an inner join to the status and
 * {@code usableInFormula = true}), so a material without a status or with an unticked status is not offered.
 *
 * <p>
 * The rule is checked only when a raw material is newly assigned to a line. Unticking the flag does not change existing
 * formulas: a line's current material is never re-checked, and reading a composition applies no rule.
 *
 * @since 1.0
 */
public final class RawMaterialFormulaEligibility {

    private RawMaterialFormulaEligibility() {
    }

    /**
     * Whether a raw material whose internal status carries the given flag may enter a composition.
     *
     * @param usableInFormula the status's {@code usableInFormula} flag, {@code null} when the material has no status
     * @return true only when the material has a status and that status is usable in formulas
     */
    public static boolean isEligible(Boolean usableInFormula) {
        return Boolean.TRUE.equals(usableInFormula);
    }
}

package com.genericsoftware.regplatform.core.dto.formula;

/**
 * How a new Formula is initialised (MP-612 §3.2).
 *
 * <p>
 * This is one of the rare cases where a real Java enum is correct rather than reference data: the set is a request
 * payload discriminator fixed by the creation code itself, with no admin surface, no UI management list and nothing
 * persisted - the chosen source only decides whether provenance is recorded. Adding a member necessarily means writing
 * new creation logic, so it cannot be a data-driven choice.
 *
 * <p>
 * Both duplicate modes behave identically server-side; they differ only in how the client picked the source formula
 * ({@code DUPLICATE_LAST} preselects the Variant's most recent one). Either way the new formula always starts in
 * {@code DEVELOPMENT} and the source formula is never modified.
 *
 * @since 1.0
 */
public enum FormulaCreationSource {

    /** Start from an empty formula; no provenance is recorded. */
    BLANK,

    /** Duplicate the most recent formula of the same Variant. */
    DUPLICATE_LAST,

    /** Duplicate a formula chosen from anywhere in the catalogue. */
    DUPLICATE_OTHER;

    /**
     * Whether this source duplicates an existing formula and therefore requires a source formula.
     *
     * @return true for both duplicate modes, false for {@link #BLANK}
     */
    public boolean isDuplication() {
        return this != BLANK;
    }
}

package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.exception.BusinessRuleException;

import java.math.BigDecimal;

/**
 * The MP-731 percentage rule for a composition entry: the "% used" is mandatory as soon as a minimum or a maximum
 * percentage is entered, and the three values must be ordered {@code min <= used <= max}.
 *
 * <p>
 * This is the single code path for the rule, shared by {@link IngredientCompositionService} (main/ingredient
 * composition) and {@link AllergenCompositionService} (allergen table), on both add and edit, so that no entry point
 * can enforce a different variant of it. Impurity composition is deliberately <em>not</em> a caller: an impurity
 * legitimately carries a min/max with no "% used".
 *
 * <p>
 * Callers must pass the <strong>values that will be stored</strong> — the three percentages of the row as it will exist
 * once the operation completes, not a merge of the request with what is on the entity today. On both add and edit those
 * are simply the request's own three values: the create request
 * ({@link com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest}) and the two update
 * requests ({@link com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest},
 * {@link com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest}) all carry the three
 * percentages as plain nullable {@code BigDecimal} components with replacement semantics, which the mappers assign
 * unconditionally:
 *
 * <pre>
 * CompositionPercentageValidator.validate(request.percentageUsed(), request.percentageMin(), request.percentageMax());
 * </pre>
 *
 * <p>
 * Validating exactly what will be written is what makes the rule's own repair path reachable: a user looking at a
 * legacy row that carries a min and a max but no "% used" can empty all three fields, and the request then stores three
 * nulls instead of being refused for a breach it has just removed (MP-731 AC3, AC5). "No percentage at all" is legal —
 * all three values {@code null} is valid, which is why {@code percentage_used} remains nullable in the schema.
 *
 * <p>
 * Comparison uses {@link BigDecimal#compareTo(BigDecimal)}, never {@code equals}: the stored values arrive from
 * {@code numeric(p,s)} columns at the column's scale while a request value parses at its own scale, and {@code equals}
 * is scale-sensitive — it would report {@code 5} and {@code 5.000000} as different and reject a boundary value that is
 * exactly on the minimum.
 *
 * @see IngredientCompositionService
 * @see AllergenCompositionService
 * @since 4.6
 */
public final class CompositionPercentageValidator {

    /** Message key: a min or a max was entered without a "% used". */
    static final String PERCENTAGE_USED_REQUIRED_KEY = "exception.composition.percentage.used.required";

    /** Message key: the "% used" is below the minimum percentage. */
    static final String PERCENTAGE_USED_BELOW_MIN_KEY = "exception.composition.percentage.used.below.min";

    /** Message key: the "% used" is above the maximum percentage. */
    static final String PERCENTAGE_USED_ABOVE_MAX_KEY = "exception.composition.percentage.used.above.max";

    /** Message key: the minimum percentage is greater than the maximum percentage (pre-existing key). */
    static final String INVALID_PERCENTAGE_RANGE_KEY = "exception.composition.invalid.percentage.range";

    private CompositionPercentageValidator() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Validates the three percentages one composition entry is about to hold.
     *
     * <p>
     * Rules, applied in this order, so that the breach reported is the most fundamental one:
     * <ol>
     * <li>{@code min > max} → {@value #INVALID_PERCENTAGE_RANGE_KEY} (arguments: min, max)</li>
     * <li>a min or a max is set but the "% used" is {@code null} → {@value #PERCENTAGE_USED_REQUIRED_KEY}</li>
     * <li>{@code used < min} → {@value #PERCENTAGE_USED_BELOW_MIN_KEY} (arguments: used, min)</li>
     * <li>{@code used > max} → {@value #PERCENTAGE_USED_ABOVE_MAX_KEY} (arguments: used, max)</li>
     * </ol>
     *
     * <p>
     * The {@code min > max} test has to come first to be reachable at all. Reaching it last would require
     * {@code used >= min} and {@code used <= max} to have already held, which forces {@code min <= max} and contradicts
     * the test itself — so the pre-existing range message could never be produced and the whole branch would be dead.
     * The order changes nothing about <em>which</em> inputs are refused (every ordering of these four rules refuses
     * exactly the same set), only which message a {@code min > max} entry gets, and naming "minimum greater than
     * maximum" is more useful than telling the user their "% used" is below a minimum that is itself invalid.
     *
     * <p>
     * Any value may be {@code null}, meaning "not entered"; all three {@code null} is valid and no exception is thrown.
     * The individual 0.000001–100.000000 bounds of each value are a separate, field-level concern and are not checked
     * here.
     *
     * @param used the usage percentage the entry will hold, {@code null} when not entered
     * @param min the minimum percentage the entry will hold, {@code null} when not entered
     * @param max the maximum percentage the entry will hold, {@code null} when not entered
     * @throws BusinessRuleException if the "% used" is missing while a min or a max is entered, or if the three values
     * are not ordered {@code min <= used <= max}
     */
    public static void validate(BigDecimal used, BigDecimal min, BigDecimal max) {
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new BusinessRuleException(INVALID_PERCENTAGE_RANGE_KEY, min, max);
        }
        if (used == null) {
            if (min != null || max != null) {
                throw new BusinessRuleException(PERCENTAGE_USED_REQUIRED_KEY);
            }
            return;
        }
        if (min != null && used.compareTo(min) < 0) {
            throw new BusinessRuleException(PERCENTAGE_USED_BELOW_MIN_KEY, used, min);
        }
        if (max != null && used.compareTo(max) > 0) {
            throw new BusinessRuleException(PERCENTAGE_USED_ABOVE_MAX_KEY, used, max);
        }
    }
}

package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the MP-731 percentage rule (AC1, AC2, AC3) in isolation from the two services that apply it.
 *
 * <p>
 * Every refusal asserts the exact message key, because the key is the contract the i18n layer resolves — a test that
 * only asserted "a BusinessRuleException was thrown" would still pass if two rules swapped their messages.
 */
@DisplayName("CompositionPercentageValidator Unit Tests")
class CompositionPercentageValidatorTest {

    private static final BigDecimal MIN = new BigDecimal("2.000000");
    private static final BigDecimal MAX = new BigDecimal("5.000000");

    private static final String REQUIRED_KEY = "exception.composition.percentage.used.required";
    private static final String BELOW_MIN_KEY = "exception.composition.percentage.used.below.min";
    private static final String ABOVE_MAX_KEY = "exception.composition.percentage.used.above.max";
    private static final String RANGE_KEY = "exception.composition.invalid.percentage.range";

    @Test
    @DisplayName("AC3: a substance with no min, no max and no % used is valid")
    void validate_accepts_when_allThreePercentagesAreNull() {
        // Given / When / Then
        assertThatCode(() -> CompositionPercentageValidator.validate(null, null, null)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC3: a % used on its own, with no min and no max, is valid")
    void validate_accepts_when_onlyUsedIsEntered() {
        // Given / When / Then
        assertThatCode(() -> CompositionPercentageValidator.validate(new BigDecimal("3"), null, null))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC1: % used is required when both the min and the max are entered")
    void validate_refusesWithRequiredKey_when_minAndMaxAreEnteredWithoutUsed() {
        // When
        BusinessRuleException thrown = refusalFor(null, MIN, MAX);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
    }

    @Test
    @DisplayName("AC1: % used is required when only the min is entered")
    void validate_refusesWithRequiredKey_when_onlyMinIsEnteredWithoutUsed() {
        // When
        BusinessRuleException thrown = refusalFor(null, MIN, null);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
    }

    @Test
    @DisplayName("AC1: % used is required when only the max is entered")
    void validate_refusesWithRequiredKey_when_onlyMaxIsEnteredWithoutUsed() {
        // When
        BusinessRuleException thrown = refusalFor(null, null, MAX);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
    }

    @Test
    @DisplayName("AC1: the required message carries no parameters, so no placeholder is left unresolved")
    void validate_refusesWithoutParameters_when_usedIsMissing() {
        // When
        BusinessRuleException thrown = refusalFor(null, MIN, MAX);

        // Then
        assertThat(thrown.getParameters()).isEmpty();
    }

    @Test
    @DisplayName("AC2: % used below the minimum is refused, naming the used value and the minimum")
    void validate_refusesWithBelowMinKey_when_usedIsLowerThanMin() {
        // When
        BusinessRuleException thrown = refusalFor(new BigDecimal("1.5"), MIN, MAX);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        assertThat(thrown.getParameters()).containsExactly(new BigDecimal("1.5"), MIN);
    }

    @Test
    @DisplayName("AC2: % used above the maximum is refused, naming the used value and the maximum")
    void validate_refusesWithAboveMaxKey_when_usedIsGreaterThanMax() {
        // When
        BusinessRuleException thrown = refusalFor(new BigDecimal("7"), MIN, MAX);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        assertThat(thrown.getParameters()).containsExactly(new BigDecimal("7"), MAX);
    }

    @Test
    @DisplayName("AC2: a minimum greater than the maximum is refused with the pre-existing range message")
    void validate_refusesWithRangeKey_when_minIsGreaterThanMax() {
        // When
        BusinessRuleException thrown = refusalFor(new BigDecimal("3"), MAX, MIN);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
        assertThat(thrown.getParameters()).containsExactly(MAX, MIN);
    }

    @Test
    @DisplayName("AC2: a minimum greater than the maximum is refused even when no % used was entered")
    void validate_refusesWithRangeKey_when_minIsGreaterThanMaxAndUsedIsMissing() {
        // When
        BusinessRuleException thrown = refusalFor(null, MAX, MIN);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
    }

    @Test
    @DisplayName("AC2: min <= used <= max is accepted")
    void validate_accepts_when_usedIsInsideTheRange() {
        // Given / When / Then
        assertThatCode(() -> CompositionPercentageValidator.validate(new BigDecimal("3"), MIN, MAX))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC2: % used exactly on the minimum is accepted, whatever the scale of the two values")
    void validate_accepts_when_usedEqualsMinAtADifferentScale() {
        // Given / When / Then - 2 vs 2.000000: equals() would call these different, compareTo does not
        assertThatCode(() -> CompositionPercentageValidator.validate(new BigDecimal("2"), MIN, MAX))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC2: % used exactly on the maximum is accepted, whatever the scale of the two values")
    void validate_accepts_when_usedEqualsMaxAtADifferentScale() {
        // Given / When / Then
        assertThatCode(() -> CompositionPercentageValidator.validate(new BigDecimal("5.00"), MIN, MAX))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC2: min equal to max at different scales is a valid range, not min > max")
    void validate_accepts_when_minEqualsMaxAtADifferentScale() {
        // Given / When / Then
        assertThatCode(() -> CompositionPercentageValidator.validate(new BigDecimal("2.0"), new BigDecimal("2"),
                new BigDecimal("2.000000"))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AC2: a min with no max still bounds the % used from below")
    void validate_refusesWithBelowMinKey_when_usedIsLowerThanMinAndNoMaxIsEntered() {
        // When
        BusinessRuleException thrown = refusalFor(new BigDecimal("1"), MIN, null);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
    }

    @Test
    @DisplayName("AC2: a max with no min still bounds the % used from above")
    void validate_refusesWithAboveMaxKey_when_usedIsGreaterThanMaxAndNoMinIsEntered() {
        // When
        BusinessRuleException thrown = refusalFor(new BigDecimal("9"), null, MAX);

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
    }

    /**
     * Runs the validator and returns the refusal it must raise, failing the test if it accepts the values.
     *
     * @param used the effective usage percentage
     * @param min the effective minimum percentage
     * @param max the effective maximum percentage
     * @return the thrown exception, for assertions on its message key and parameters
     */
    private static BusinessRuleException refusalFor(BigDecimal used, BigDecimal min, BigDecimal max) {
        return assertThrows(BusinessRuleException.class, () -> CompositionPercentageValidator.validate(used, min, max));
    }
}

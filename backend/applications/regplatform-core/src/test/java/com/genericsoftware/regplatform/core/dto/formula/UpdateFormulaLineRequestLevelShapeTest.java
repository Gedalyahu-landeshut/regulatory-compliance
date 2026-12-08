package com.genericsoftware.regplatform.core.dto.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean Validation tests for the SHAPE of {@link UpdateFormulaLineRequest#notIncludedLevel()} (MP-691).
 *
 * <p>
 * <strong>Why the shape is pinned at this layer and not only in the service.</strong> The level is the one piece of
 * free text this record carries that the server echoes back: an unknown value is refused with
 * {@code exception.formula.line.not.included.level.unknown}, which renders the submitted string as {@code {0}}. A value
 * holding a newline, echoed or logged, forges a line in the server's log. The whitelist below therefore runs BEFORE the
 * controller is entered, so no untrusted text ever reaches a formatter; the service still matches the value against
 * {@link NotIncludedLevel} and remains the authority for the business refusal.
 *
 * <p>
 * {@code null} stays valid - it is how the grid clears the level when the "Not included" box is unticked, and it is
 * what every raw-material line on a formula that is not a pre-mix sends.
 *
 * @see UpdateFormulaLineRequest
 * @since 1.0
 */
@DisplayName("UpdateFormulaLineRequest - exclusion level shape")
class UpdateFormulaLineRequestLevelShapeTest {

    private static final String LEVEL_VIOLATION = "{validation.formula.line.not.included.level.invalid}";

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private static UpdateFormulaLineRequest withLevel(String level) {
        return new UpdateFormulaLineRequest("A", UUID.randomUUID(), null, new BigDecimal("5"), false, null, null, true,
                level);
    }

    private static Set<String> violationsOf(String level) {
        return validator.validate(withLevel(level)).stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("a level carrying an EMBEDDED NEWLINE is refused before the request reaches the service")
    void validate_refusesTheLevel_when_itCarriesAnEmbeddedNewline() {
        assertThat(violationsOf("THIS_PREMIX\nWARN forged log line")).contains("notIncludedLevel: " + LEVEL_VIOLATION);
    }

    @Test
    @DisplayName("a carriage return, a tab and a value longer than the column are refused too")
    void validate_refusesTheLevel_when_itIsMalformedOrTooLong() {
        assertThat(violationsOf("THIS_PREMIX\r\n")).contains("notIncludedLevel: " + LEVEL_VIOLATION);
        assertThat(violationsOf("\tFINAL_FORMULA")).contains("notIncludedLevel: " + LEVEL_VIOLATION);
        assertThat(violationsOf("x".repeat(FormulaPhaseLine.MAX_NOT_INCLUDED_LEVEL_LENGTH + 1)))
                .contains("notIncludedLevel: " + LEVEL_VIOLATION);
    }

    @Test
    @DisplayName("an unknown but well-shaped code is refused here as well - the whitelist is the two codes, not a charset")
    void validate_refusesTheLevel_when_theCodeIsUnknown() {
        assertThat(violationsOf("this_premix")).contains("notIncludedLevel: " + LEVEL_VIOLATION);
    }

    @Test
    @DisplayName("both real codes and a null level pass, because null is how the grid clears the pair")
    void validate_acceptsTheLevel_when_itIsAKnownCodeOrNull() {
        for (NotIncludedLevel level : NotIncludedLevel.values()) {
            assertThat(violationsOf(level.name())).isEmpty();
        }
        Set<ConstraintViolation<UpdateFormulaLineRequest>> none = validator.validate(withLevel(null));
        assertThat(none).isEmpty();
    }
}

package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean Validation tests for the non-price field shapes on the raw material site request records.
 *
 * <p>
 * Both shapes are derived from the schema, not chosen: {@code rawmaterial_site.rawmaterial_code} is
 * {@code varchar(100)}, and {@code rawmaterial_site.currency_code} is a 3-character foreign key onto
 * {@code currency.code}. Before these constraints existed a 101-character code reached the database, and a blank
 * currency code that arrived without a price slipped past the pricing rule and reached
 * {@code fk_rawmaterial_site_currency} as an opaque 500 rather than a localized 400.
 *
 * <p>
 * On the update record both constraints sit <em>inside</em> the {@code Optional}. That placement is the thing most
 * likely to be got wrong — a constraint written outside the container is silently never applied to the value — so each
 * rejection is asserted against the update record as well as the create record.
 *
 * @since 1.0
 */
@DisplayName("RawmaterialSite request field shapes")
class RawmaterialSiteFieldShapesTest {

    private static final int CODE_MAX_LENGTH = 100;
    private static final String CODE_SIZE_VIOLATION = "rawmaterialCode: {validation.rawmaterial.site.code.size}";
    private static final String CURRENCY_PATTERN_VIOLATION =
            "currencyCode: {validation.rawmaterial.site.currency.code.pattern}";

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private CreateRawmaterialSiteRequest createWith(String rawmaterialCode, String currencyCode) {
        return new CreateRawmaterialSiteRequest(UUID.randomUUID(), rawmaterialCode, null, null, null, currencyCode);
    }

    private UpdateRawmaterialSiteRequest updateWith(String rawmaterialCode, String currencyCode) {
        return new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.ofNullable(rawmaterialCode), null,
                Optional.empty(), Optional.empty(), Optional.ofNullable(currencyCode));
    }

    /**
     * Renders each violation as {@code <propertyPath>: <messageTemplate>} so an assertion pins both the offending field
     * and the constraint that rejected it — a test cannot pass by tripping a different constraint on a different
     * component.
     *
     * @param violations the raw violations
     * @return one rendered string per violation
     */
    private Set<String> violationsOf(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(violation -> violation.getPropertyPath() + ": " + violation.getMessageTemplate())
                .collect(Collectors.toSet());
    }

    @Test
    @DisplayName("create accepts a raw material code of exactly the column length")
    void create_accepts_when_codeIsExactlyColumnLength() {
        assertThat(validator.validate(createWith("X".repeat(CODE_MAX_LENGTH), "EUR"))).isEmpty();
    }

    @Test
    @DisplayName("create rejects a raw material code one character past the column")
    void create_rejects_when_codeExceedsColumnLength() {
        assertThat(violationsOf(validator.validate(createWith("X".repeat(CODE_MAX_LENGTH + 1), "EUR"))))
                .containsExactly(CODE_SIZE_VIOLATION);
    }

    @Test
    @DisplayName("update accepts a raw material code of exactly the column length")
    void update_accepts_when_codeIsExactlyColumnLength() {
        assertThat(validator.validate(updateWith("X".repeat(CODE_MAX_LENGTH), "EUR"))).isEmpty();
    }

    @Test
    @DisplayName("update rejects a raw material code one character past the column")
    void update_rejects_when_codeExceedsColumnLength() {
        assertThat(violationsOf(validator.validate(updateWith("X".repeat(CODE_MAX_LENGTH + 1), "EUR"))))
                .containsExactly(CODE_SIZE_VIOLATION);
    }

    @Test
    @DisplayName("create accepts an absent raw material code and an absent currency code")
    void create_accepts_when_optionalFieldsAreNull() {
        assertThat(validator.validate(createWith(null, null))).isEmpty();
    }

    @Test
    @DisplayName("update accepts absent components, which leave their columns unchanged")
    void update_accepts_when_optionalFieldsAreAbsent() {
        assertThat(validator.validate(updateWith(null, null))).isEmpty();
    }

    @Test
    @DisplayName("create rejects a blank currency code")
    void create_rejects_when_currencyCodeIsBlank() {
        assertThat(violationsOf(validator.validate(createWith("RM001", ""))))
                .containsExactly(CURRENCY_PATTERN_VIOLATION);
    }

    @Test
    @DisplayName("create rejects a whitespace-only currency code of the right length")
    void create_rejects_when_currencyCodeIsThreeSpaces() {
        // A length check alone would accept this: three spaces are three characters.
        assertThat(violationsOf(validator.validate(createWith("RM001", "   "))))
                .containsExactly(CURRENCY_PATTERN_VIOLATION);
    }

    @Test
    @DisplayName("update rejects a blank currency code")
    void update_rejects_when_currencyCodeIsBlank() {
        assertThat(violationsOf(validator.validate(updateWith("RM001", ""))))
                .containsExactly(CURRENCY_PATTERN_VIOLATION);
    }

    @Test
    @DisplayName("update rejects a currency code that is not three letters")
    void update_rejects_when_currencyCodeIsWrongLength() {
        assertThat(violationsOf(validator.validate(updateWith("RM001", "EURO"))))
                .containsExactly(CURRENCY_PATTERN_VIOLATION);
    }
}

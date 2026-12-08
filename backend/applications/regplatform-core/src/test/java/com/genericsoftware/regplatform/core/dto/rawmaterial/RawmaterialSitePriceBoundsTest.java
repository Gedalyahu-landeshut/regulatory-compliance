package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean Validation tests for the standard price bounds on the raw material site request records.
 *
 * <p>
 * The bounds are derived from the column, not chosen: {@code rawmaterial_site.price_per_unit} is {@code numeric(10,4)},
 * so the representable range is {@code 0.0000} to {@code 999999.9999} with at most four decimal places. Zero is
 * accepted deliberately — a free sample is a real standard price.
 *
 * <p>
 * Both records carry the same two constraints, so both are exercised here; a bound added to only one of them is the
 * exact regression these tests catch.
 *
 * <p>
 * <b>{@code @Digits} counts scale, not numeric value.</b> Hibernate Validator's
 * {@code DigitsValidatorForNumber.isValid} calls {@code stripTrailingZeros()} only on the branch that parses a
 * non-{@code BigDecimal} {@link Number} from its {@code toString()}; a {@link BigDecimal} argument — which
 * {@code pricePerUnit} always is — is used as received, so the fraction count is plain {@link BigDecimal#scale()}.
 * {@code 1.50000} therefore has four significant zeros of padding and a scale of 5, and is <em>rejected</em> by
 * {@code fraction = 4} even though it is numerically {@code 1.5}. That is the value the tests below pin, because it is
 * the only one that distinguishes scale-counting from value-counting.
 *
 * @since 1.0
 */
@DisplayName("RawmaterialSite request price bounds")
class RawmaterialSitePriceBoundsTest {

    private static final String MIN_VIOLATION = "pricePerUnit: {validation.rawmaterial.site.price.min}";
    private static final String DIGITS_VIOLATION = "pricePerUnit: {validation.rawmaterial.site.price.digits}";

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private CreateRawmaterialSiteRequest createWithPrice(BigDecimal price) {
        return new CreateRawmaterialSiteRequest(UUID.randomUUID(), "RM001", price, UUID.randomUUID(), null, "EUR");
    }

    private UpdateRawmaterialSiteRequest updateWithPrice(BigDecimal price) {
        return new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("RM001"), price,
                Optional.of(UUID.randomUUID()), Optional.empty(), Optional.of("EUR"));
    }

    /**
     * Renders each violation as {@code <propertyPath>: <messageTemplate>} so an assertion pins both the offending field
     * and the constraint that rejected it — a test cannot pass by tripping a different constraint on a different
     * component.
     */
    private Set<String> violationsOf(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(violation -> violation.getPropertyPath() + ": " + violation.getMessageTemplate())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("create accepts a price of exactly zero")
    void create_accepts_when_priceIsZero() {
        assertThat(validator.validate(createWithPrice(new BigDecimal("0.0000")))).isEmpty();
    }

    @Test
    @DisplayName("create accepts the largest value the column can hold")
    void create_accepts_when_priceIsColumnMaximum() {
        assertThat(validator.validate(createWithPrice(new BigDecimal("999999.9999")))).isEmpty();
    }

    @Test
    @DisplayName("create accepts a null price")
    void create_accepts_when_priceIsNull() {
        assertThat(validator.validate(createWithPrice(null))).isEmpty();
    }

    @Test
    @DisplayName("create rejects a negative price")
    void create_rejects_when_priceIsNegative() {
        assertThat(violationsOf(validator.validate(createWithPrice(new BigDecimal("-0.0001")))))
                .containsExactly(MIN_VIOLATION);
    }

    @Test
    @DisplayName("create rejects a price one integer digit past the column")
    void create_rejects_when_priceExceedsColumnPrecision() {
        assertThat(violationsOf(validator.validate(createWithPrice(new BigDecimal("1000000.0000")))))
                .containsExactly(DIGITS_VIOLATION);
    }

    @Test
    @DisplayName("create rejects a price with more decimals than the column stores")
    void create_rejects_when_priceHasTooManyDecimals() {
        assertThat(violationsOf(validator.validate(createWithPrice(new BigDecimal("1.00001")))))
                .containsExactly(DIGITS_VIOLATION);
    }

    @Test
    @DisplayName("create rejects a price padded past the column scale with trailing zeros")
    void create_rejects_when_priceScaleExceedsColumnDespiteTrailingZeros() {
        assertThat(violationsOf(validator.validate(createWithPrice(new BigDecimal("1.50000")))))
                .containsExactly(DIGITS_VIOLATION);
    }

    @Test
    @DisplayName("update accepts a price of exactly zero")
    void update_accepts_when_priceIsZero() {
        assertThat(validator.validate(updateWithPrice(new BigDecimal("0.0000")))).isEmpty();
    }

    @Test
    @DisplayName("update accepts the largest value the column can hold")
    void update_accepts_when_priceIsColumnMaximum() {
        assertThat(validator.validate(updateWithPrice(new BigDecimal("999999.9999")))).isEmpty();
    }

    @Test
    @DisplayName("update accepts a null price, which clears the column")
    void update_accepts_when_priceIsNull() {
        assertThat(validator.validate(updateWithPrice(null))).isEmpty();
    }

    @Test
    @DisplayName("update rejects a negative price")
    void update_rejects_when_priceIsNegative() {
        assertThat(violationsOf(validator.validate(updateWithPrice(new BigDecimal("-5.0000")))))
                .containsExactly(MIN_VIOLATION);
    }

    @Test
    @DisplayName("update rejects a price one integer digit past the column")
    void update_rejects_when_priceExceedsColumnPrecision() {
        assertThat(violationsOf(validator.validate(updateWithPrice(new BigDecimal("1000000.0000")))))
                .containsExactly(DIGITS_VIOLATION);
    }

    @Test
    @DisplayName("update rejects a price with more decimals than the column stores")
    void update_rejects_when_priceHasTooManyDecimals() {
        assertThat(violationsOf(validator.validate(updateWithPrice(new BigDecimal("1.00001")))))
                .containsExactly(DIGITS_VIOLATION);
    }

    @Test
    @DisplayName("update rejects a price padded past the column scale with trailing zeros")
    void update_rejects_when_priceScaleExceedsColumnDespiteTrailingZeros() {
        assertThat(violationsOf(validator.validate(updateWithPrice(new BigDecimal("1.50000")))))
                .containsExactly(DIGITS_VIOLATION);
    }
}

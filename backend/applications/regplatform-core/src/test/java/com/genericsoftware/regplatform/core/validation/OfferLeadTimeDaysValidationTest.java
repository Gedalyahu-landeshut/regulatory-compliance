package com.genericsoftware.regplatform.core.validation;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferUpdateRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean-validation coverage for the offer's {@code leadTimeDays} field (MP-707).
 *
 * <p>
 * The field was retyped from a free-text {@code String} to an {@code Integer} number of days, guarded by
 * {@code @PositiveOrZero} on both the create and the update request — mirroring the sibling
 * {@code alternative_supplier.lead_time_days}. These tests are the regression guard for that rule: a negative value
 * must be refused on <em>both</em> request shapes, while zero and "not supplied" remain legal.
 *
 * @since 5.1
 */
@DisplayName("Offer leadTimeDays — @PositiveOrZero constraint")
class OfferLeadTimeDaysValidationTest {

    private static Validator validator;

    private static final UUID UNIT_ID = UUID.randomUUID();

    private static final String MESSAGE_TEMPLATE = "{validation.offer.lead.time.positive}";

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static OfferCreateRequest createWith(Integer leadTimeDays) {
        return new OfferCreateRequest("EUR", UNIT_ID, leadTimeDays, LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31));
    }

    private static OfferUpdateRequest updateWith(Optional<Integer> leadTimeDays) {
        return new OfferUpdateRequest(Optional.empty(), Optional.empty(), leadTimeDays, Optional.empty(),
                Optional.empty());
    }

    // -------------------------------------------------------------------------
    // OfferCreateRequest
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("OfferCreateRequest")
    class CreateRequest {

        @Test
        @DisplayName("negative lead time → violation carrying the i18n key")
        void negative_isRejected() {
            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(createWith(-1));

            assertThat(violations).hasSize(1);
            ConstraintViolation<OfferCreateRequest> violation = violations.iterator().next();
            assertThat(violation.getPropertyPath()).hasToString("leadTimeDays");
            assertThat(violation.getMessageTemplate()).isEqualTo(MESSAGE_TEMPLATE);
        }

        @Test
        @DisplayName("zero → accepted (a same-day lead time is legal)")
        void zero_isAccepted() {
            assertThat(validator.validate(createWith(0))).isEmpty();
        }

        @Test
        @DisplayName("positive → accepted")
        void positive_isAccepted() {
            assertThat(validator.validate(createWith(15))).isEmpty();
        }

        @Test
        @DisplayName("null → accepted (the field is optional)")
        void nullValue_isAccepted() {
            assertThat(validator.validate(createWith(null))).isEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // OfferUpdateRequest — the constraint sits inside the Optional
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("OfferUpdateRequest")
    class UpdateRequest {

        @Test
        @DisplayName("negative lead time → violation carrying the i18n key")
        void negative_isRejected() {
            Set<ConstraintViolation<OfferUpdateRequest>> violations = validator.validate(updateWith(Optional.of(-1)));

            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessageTemplate()).isEqualTo(MESSAGE_TEMPLATE);
        }

        @Test
        @DisplayName("zero → accepted")
        void zero_isAccepted() {
            assertThat(validator.validate(updateWith(Optional.of(0)))).isEmpty();
        }

        @Test
        @DisplayName("positive → accepted")
        void positive_isAccepted() {
            assertThat(validator.validate(updateWith(Optional.of(15)))).isEmpty();
        }

        @Test
        @DisplayName("absent → accepted (partial update leaves the column untouched)")
        void absent_isAccepted() {
            assertThat(validator.validate(updateWith(Optional.empty()))).isEmpty();
        }
    }
}

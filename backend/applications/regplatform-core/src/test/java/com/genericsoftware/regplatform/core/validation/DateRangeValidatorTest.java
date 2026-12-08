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

@DisplayName("DateRangeValidator — @ValidDateRange constraint")
class DateRangeValidatorTest {

    private static Validator validator;

    private static final UUID UNIT_ID = UUID.randomUUID();

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    // -------------------------------------------------------------------------
    // OfferCreateRequest
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("OfferCreateRequest")
    class CreateRequest {

        @Test
        @DisplayName("validFrom before validTo → no violation")
        void validFromBeforeValidTo_noViolation() {
            OfferCreateRequest req =
                    new OfferCreateRequest("EUR", UNIT_ID, null, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
                    .doesNotContain("validTo");
        }

        @Test
        @DisplayName("validFrom equals validTo → violation on validTo")
        void validFromEqualsValidTo_violation() {
            LocalDate same = LocalDate.of(2025, 6, 1);
            OfferCreateRequest req = new OfferCreateRequest("EUR", UNIT_ID, null, same, same);

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).contains("validTo");
        }

        @Test
        @DisplayName("validFrom after validTo → violation on validTo")
        void validFromAfterValidTo_violation() {
            OfferCreateRequest req =
                    new OfferCreateRequest("EUR", UNIT_ID, null, LocalDate.of(2025, 12, 31), LocalDate.of(2025, 1, 1));

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).contains("validTo");
        }

        @Test
        @DisplayName("validFrom null → no violation (rule skipped)")
        void validFromNull_noViolation() {
            OfferCreateRequest req = new OfferCreateRequest("EUR", UNIT_ID, null, null, LocalDate.of(2025, 12, 31));

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).doesNotContain("validTo");
        }

        @Test
        @DisplayName("validTo null → no violation (rule skipped)")
        void validToNull_noViolation() {
            OfferCreateRequest req = new OfferCreateRequest("EUR", UNIT_ID, null, LocalDate.of(2025, 1, 1), null);

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).doesNotContain("validTo");
        }

        @Test
        @DisplayName("both dates null → no violation")
        void bothDatesNull_noViolation() {
            OfferCreateRequest req = new OfferCreateRequest("EUR", UNIT_ID, null, null, null);

            Set<ConstraintViolation<OfferCreateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).doesNotContain("validTo");
        }
    }

    // -------------------------------------------------------------------------
    // OfferUpdateRequest (Optional<LocalDate>)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("OfferUpdateRequest — Optional<LocalDate>")
    class UpdateRequest {

        @Test
        @DisplayName("validFrom before validTo → no violation")
        void validFromBeforeValidTo_noViolation() {
            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.of(LocalDate.of(2025, 1, 1)), Optional.of(LocalDate.of(2025, 12, 31)));

            Set<ConstraintViolation<OfferUpdateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).doesNotContain("validTo");
        }

        @Test
        @DisplayName("validFrom after validTo → violation on validTo")
        void validFromAfterValidTo_violation() {
            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.of(LocalDate.of(2025, 12, 31)), Optional.of(LocalDate.of(2025, 1, 1)));

            Set<ConstraintViolation<OfferUpdateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).contains("validTo");
        }

        @Test
        @DisplayName("empty Optionals → no violation (rule skipped)")
        void emptyOptionals_noViolation() {
            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty());

            Set<ConstraintViolation<OfferUpdateRequest>> violations = validator.validate(req);

            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).doesNotContain("validTo");
        }
    }
}

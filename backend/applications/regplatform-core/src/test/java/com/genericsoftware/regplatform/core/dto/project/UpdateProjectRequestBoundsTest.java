package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean Validation tests for the MP-729 bounds on {@link UpdateProjectRequest}: the amounts in its groups, the length of
 * the brief texts and the size of the two selection lists.
 *
 * <p>
 * The bounds mirror the columns: price targets are {@code NUMERIC(14,4)} and sample amounts {@code NUMERIC(12,3)}, both
 * non-negative ({@code chk_project_price_targets_non_negative}, {@code chk_project_sample_amounts_non_negative}). The
 * constraints sit inside {@code Optional<@Valid ...>}, so these tests also pin that validation CASCADES into a present
 * group - without the {@code @Valid} a negative price would reach the database CHECK as an opaque 500. The brief texts
 * are {@code TEXT} and the lists unbounded link tables, so their caps exist only here.
 */
@DisplayName("UpdateProjectRequest bounds")
class UpdateProjectRequestBoundsTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private static UpdateProjectRequest withGroups(UpdateProjectRequest.PricingFields pricing,
            UpdateProjectRequest.SampleFields samples) {
        return new UpdateProjectRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.ofNullable(pricing), Optional.ofNullable(samples),
                Optional.empty(), Optional.empty());
    }

    private static Set<String> templatesOf(UpdateProjectRequest request) {
        Set<ConstraintViolation<UpdateProjectRequest>> violations = validator.validate(request);
        return violations.stream().map(ConstraintViolation::getMessageTemplate).collect(Collectors.toSet());
    }

    @Test
    @DisplayName("accepts zero and the largest representable values")
    void validate_accepts_when_valuesAtBounds() {
        UpdateProjectRequest request = withGroups(
                new UpdateProjectRequest.PricingFields("EUR", BigDecimal.ZERO, new BigDecimal("9999999999.9999"), null),
                new UpdateProjectRequest.SampleFields(new BigDecimal("999999999.999"), UUID.randomUUID(),
                        BigDecimal.ZERO, UUID.randomUUID()));

        assertThat(templatesOf(request)).isEmpty();
    }

    @Test
    @DisplayName("rejects a negative price target inside a present pricing group")
    void validate_rejects_when_priceTargetNegative() {
        UpdateProjectRequest request =
                withGroups(new UpdateProjectRequest.PricingFields("EUR", new BigDecimal("-0.01"), null, null), null);

        assertThat(templatesOf(request)).containsExactly("{validation.project.price.target.min}");
    }

    @Test
    @DisplayName("rejects a price target with more than 10 integer digits")
    void validate_rejects_when_priceTargetTooLarge() {
        UpdateProjectRequest request = withGroups(
                new UpdateProjectRequest.PricingFields("EUR", null, null, new BigDecimal("10000000000")), null);

        assertThat(templatesOf(request)).containsExactly("{validation.project.price.target.digits}");
    }

    @Test
    @DisplayName("rejects a negative bulk weight and a sample quantity with more than 3 decimals")
    void validate_rejects_when_sampleAmountsOutOfBounds() {
        UpdateProjectRequest request = withGroups(null, new UpdateProjectRequest.SampleFields(new BigDecimal("1.0001"),
                UUID.randomUUID(), new BigDecimal("-1"), UUID.randomUUID()));

        assertThat(templatesOf(request)).containsExactlyInAnyOrder("{validation.project.sample.amount.digits}",
                "{validation.project.sample.amount.min}");
    }

    private static UpdateProjectRequest withBrief(UpdateProjectRequest.BriefFields brief) {
        return new UpdateProjectRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(brief), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());
    }

    private static UpdateProjectRequest withSelections(List<UUID> applicationUseIds, List<String> targetMarketCodes) {
        return new UpdateProjectRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.ofNullable(applicationUseIds), Optional.ofNullable(targetMarketCodes));
    }

    private static String text(int length) {
        return "a".repeat(length);
    }

    @Test
    @DisplayName("accepts brief texts of exactly the maximum length")
    void validate_accepts_when_briefTextsAtMaximumLength() {
        String longest = text(UpdateProjectRequest.BRIEF_TEXT_MAX_LENGTH);

        UpdateProjectRequest request =
                withBrief(new UpdateProjectRequest.BriefFields(longest, longest, longest, longest));

        assertThat(templatesOf(request)).isEmpty();
    }

    @Test
    @DisplayName("rejects each brief text one character over the maximum")
    void validate_rejects_when_briefTextsTooLong() {
        String tooLong = text(UpdateProjectRequest.BRIEF_TEXT_MAX_LENGTH + 1);

        Set<ConstraintViolation<UpdateProjectRequest>> violations =
                validator.validate(withBrief(new UpdateProjectRequest.BriefFields(tooLong, tooLong, tooLong, tooLong)));

        assertThat(violations).hasSize(4).extracting(ConstraintViolation::getMessageTemplate)
                .containsOnly("{validation.project.brief.text.size}");
    }

    @Test
    @DisplayName("accepts both selection lists at exactly the maximum size")
    void validate_accepts_when_selectionsAtMaximumSize() {
        int max = UpdateProjectRequest.SELECTION_MAX_SIZE;

        UpdateProjectRequest request =
                withSelections(Collections.nCopies(max, UUID.randomUUID()), Collections.nCopies(max, "FR"));

        assertThat(templatesOf(request)).isEmpty();
    }

    @Test
    @DisplayName("rejects both selection lists one entry over the maximum size")
    void validate_rejects_when_selectionsTooLarge() {
        int tooMany = UpdateProjectRequest.SELECTION_MAX_SIZE + 1;

        UpdateProjectRequest request =
                withSelections(Collections.nCopies(tooMany, UUID.randomUUID()), Collections.nCopies(tooMany, "FR"));

        assertThat(templatesOf(request)).containsExactlyInAnyOrder("{validation.project.application.uses.size}",
                "{validation.project.target.markets.size}");
    }
}

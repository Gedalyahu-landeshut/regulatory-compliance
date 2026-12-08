package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing allergen composition entry.
 *
 * <p>
 * This record is deliberately mixed, and the split is three components wide. {@code selectedIdentifierId},
 * {@code origins}, {@code reachRegistrationNumber} and {@code includeInMainIngredients} keep the house partial-update
 * contract ({@code Optional}, applied through {@code ifPresent}, absent leaves the column unchanged). The three
 * percentages — {@code percentageUsed}, {@code percentageMin} and {@code percentageMax} — are plain nullable components
 * with <strong>replacement semantics</strong>: the value sent is the value stored, and an absent or {@code null}
 * component sets the column to {@code NULL}.
 *
 * <p>
 * <b>Why the split (MP-731).</b> This is the {@code backend/CLAUDE.md} "clearable field" carve-out rather than the
 * house {@code Optional<T>} partial update. Jackson deserialises an omitted key and an explicit JSON {@code null} to
 * the same {@link Optional#empty()}, and {@code Optional.of(null)} throws, so an {@code Optional} component can be set
 * but never cleared. MP-731 makes the "% used" mandatory as soon as a minimum or a maximum percentage is entered, which
 * means a row that already carries a min/max without a "% used" must be repairable — and one of its two repair paths is
 * emptying all three percentage fields. That was impossible while they were {@code Optional}: the server kept the
 * stored min and max, re-applied the rule to them and answered 400, naming fields the user had just emptied. A plain
 * nullable component gives exactly the one behaviour the rule needs, without a new dependency or a new Jackson module.
 *
 * <p>
 * Contract for the three percentages:
 *
 * <pre>
 * key omitted             column set to NULL
 * "percentageMin": null   column set to NULL
 * "percentageMin": 2      column set to 2
 * </pre>
 *
 * <p>
 * Contract for every other component:
 *
 * <pre>
 * key omitted             column unchanged
 * "origins": null         column unchanged
 * "origins": "&lt;uuid&gt;"      column set to that UUID
 * </pre>
 *
 * <p>
 * A caller that intends to preserve an existing percentage must send it back; the sole client of this endpoint (the raw
 * material composition dialogs) always submits all three percentages on every save.
 *
 * <p>
 * <strong>Special Field: includeInMainIngredients</strong> When this field is provided and changes state:
 * <ul>
 * <li>false → true: Allergen moves from allergen_composition to ingredient_composition</li>
 * <li>true → false: Ingredient moves from ingredient_composition to allergen_composition</li>
 * </ul>
 *
 * <p>
 * The individual 0.000001-100.000000 bounds below mirror {@link AddSubstanceRequest} and the {@code numeric(p,s)}
 * percentage columns, so an out-of-range value comes back as a localized 400. The cross-field rule
 * {@code min <= used <= max} is a separate, service-layer concern.
 *
 * @param selectedIdentifierId optional: UUID of the substance identifier selected by the user (partial update: absent
 * leaves the column unchanged)
 * @param percentageUsed the usage percentage (replacement: absent or null clears the column; when present, 0.000001 to
 * 100.000000)
 * @param percentageMin the minimum percentage range (replacement: absent or null clears the column; when present,
 * 0.000001 to 100.000000)
 * @param percentageMax the maximum percentage range (replacement: absent or null clears the column; when present,
 * 0.000001 to 100.000000)
 * @param origins optional: UUID reference to main origin category (partial update: absent leaves the column unchanged)
 * @param reachRegistrationNumber optional: REACH registration number (partial update: absent leaves the column
 * unchanged)
 * @param includeInMainIngredients optional: toggle flag to move between tables (partial update: absent leaves the entry
 * where it is)
 * @see AddSubstanceRequest
 * @see com.genericsoftware.regplatform.core.service.rawmaterial.CompositionPercentageValidator
 * @since 1.0
 */
@Schema(description = "Update of one allergen composition entry. The three percentages are a full replacement: each is "
        + "written as sent and an omitted or null value clears it, so send all three on every save, with the entry's "
        + "current value for the ones you do not change. Every other field is a partial update: omit it to leave it "
        + "unchanged.")
public record UpdateAllergenRequest(Optional<UUID> selectedIdentifierId,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageUsed,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageMin,

        @DecimalMin(value = "0.000001", message = "validation.composition.percentage.min") @DecimalMax(
                value = "100.000000", message = "validation.composition.percentage.max") BigDecimal percentageMax,

        Optional<UUID> origins,

        Optional<String> reachRegistrationNumber,

        Optional<Boolean> includeInMainIngredients) {
}

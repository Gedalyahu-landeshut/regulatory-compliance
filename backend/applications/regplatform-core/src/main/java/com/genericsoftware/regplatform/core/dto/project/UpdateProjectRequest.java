package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a Project (partial update support).
 *
 * <p>
 * {@code code} may be changed even after variants exist - per MP-607, this does not cascade to already-created child
 * codes, which retain their original values for traceability. {@code ProjectResponse#codeChangeHasChildren()} surfaces
 * the warning; it is not a hard block.
 *
 * <p>
 * <b>Two contracts in one record (MP-729, design doc §5 obligation 7).</b> Every top-level component is
 * {@code Optional}: an omitted key and an explicit JSON {@code null} both leave the project unchanged. The brief,
 * pricing and samples fields must also be clearable, which {@code Optional} cannot express, so they are grouped per
 * card and each group is <em>replaced whole</em>:
 *
 * <pre>
 * "pricing" omitted or null                     every pricing column unchanged
 * "pricing": {"currencyCode": "EUR"}            currency set to EUR, all three targets CLEARED
 * "pricing": {"currencyCode": null, ...nulls}   every pricing column cleared
 * </pre>
 *
 * <p>
 * A present group therefore sets every one of its columns, {@code null} included; a client that wants to keep a value
 * must send it back. Each card already saves its whole section, and grouping keeps an amount and its unit in the same
 * write, which the database's pairing CHECKs require. Blank strings are stored as {@code null}; other strings are
 * stripped of leading and trailing whitespace.
 *
 * <p>
 * {@code applicationUseIds} and {@code targetMarketCodes} replace the whole set when present (an empty list clears it)
 * and leave it unchanged when absent or {@code null}. Duplicates are collapsed.
 *
 * <p>
 * <b>Size caps.</b> The brief columns are {@code TEXT}, so nothing in the database bounds them; each brief text is
 * capped at {@value #BRIEF_TEXT_MAX_LENGTH} characters - several pages, far beyond any brief the card is meant for - so
 * one request cannot store megabytes per field. Each list is capped at {@value #SELECTION_MAX_SIZE} entries: above the
 * 249 ISO 3166-1 countries with room left for the zones, so an "every market" selection is not refused, while bounding
 * the lookup each new entry costs.
 *
 * @param brief the Brief card's free texts, replaced whole when present
 * @param pricing the Pricing card's currency and price targets, replaced whole when present
 * @param samples the Samples card's amounts and units, replaced whole when present
 * @param applicationUseIds the {@code substance_application_and_use} ids the project targets, replacing the set when
 * present; at most {@value #SELECTION_MAX_SIZE}
 * @param targetMarketCodes the {@code country} codes (countries or zones) the project targets, replacing the set when
 * present; at most {@value #SELECTION_MAX_SIZE}
 * @since 1.0
 */
public record UpdateProjectRequest(Optional<String> name, Optional<String> code, Optional<UUID> rinseStatusId,
        Optional<UUID> brandId, Optional<UUID> formulationProductTypeId, Optional<UUID> labId,
        Optional<UUID> subcontractorId, Optional<List<String>> teamMemberUsernames,
        Optional<LocalDate> targetLaunchDate, Optional<String> comment, Optional<@Valid BriefFields> brief,
        Optional<@Valid PricingFields> pricing, Optional<@Valid SampleFields> samples,
        Optional<@Size(max = SELECTION_MAX_SIZE,
                message = "{validation.project.application.uses.size}") List<UUID>> applicationUseIds,
        Optional<@Size(max = SELECTION_MAX_SIZE,
                message = "{validation.project.target.markets.size}") List<String>> targetMarketCodes) {

    /** The longest brief text accepted, in characters (the columns are unbounded {@code TEXT}). */
    public static final int BRIEF_TEXT_MAX_LENGTH = 10_000;

    /** The most entries {@code applicationUseIds} or {@code targetMarketCodes} may carry. */
    public static final int SELECTION_MAX_SIZE = 500;

    /**
     * The Brief card's free texts (MP-729). <b>Replacement semantics:</b> when the group is present, every component is
     * written as sent - a {@code null}, omitted or blank component CLEARS its column. Each text is at most
     * {@value UpdateProjectRequest#BRIEF_TEXT_MAX_LENGTH} characters.
     *
     * @param targetConsumer the target consumer, {@code null} to clear
     * @param claims the claims, {@code null} to clear
     * @param formulationConstraints the formulation constraints, {@code null} to clear
     * @param packagingConstraints the packaging constraints, {@code null} to clear
     * @since 1.0
     */
    public record BriefFields(
            @Size(max = BRIEF_TEXT_MAX_LENGTH, message = "{validation.project.brief.text.size}") String targetConsumer,
            @Size(max = BRIEF_TEXT_MAX_LENGTH, message = "{validation.project.brief.text.size}") String claims,
            @Size(max = BRIEF_TEXT_MAX_LENGTH,
                    message = "{validation.project.brief.text.size}") String formulationConstraints,
            @Size(max = BRIEF_TEXT_MAX_LENGTH,
                    message = "{validation.project.brief.text.size}") String packagingConstraints) {
    }

    /**
     * The Pricing card (MP-729). <b>Replacement semantics:</b> when the group is present, every component is written as
     * sent - a {@code null} or omitted component CLEARS its column.
     *
     * <p>
     * A currency may be set alone; any price target requires a currency (checked by the service, backed by
     * {@code chk_project_price_target_currency}). Targets mirror {@code NUMERIC(14,4)}: {@code 0} to
     * {@code 9999999999.9999}, at most four decimal places. A currency newly set must exist and be active.
     *
     * @param currencyCode the currency code, {@code null} to clear
     * @param costPriceTarget the cost price target, {@code null} to clear
     * @param distributorPriceTarget the distributor price target, {@code null} to clear
     * @param retailPriceTarget the retail price target, {@code null} to clear
     * @since 1.0
     */
    public record PricingFields(String currencyCode,
            @DecimalMin(value = "0", message = "{validation.project.price.target.min}") @Digits(integer = 10,
                    fraction = 4, message = "{validation.project.price.target.digits}") BigDecimal costPriceTarget,
            @DecimalMin(value = "0", message = "{validation.project.price.target.min}") @Digits(integer = 10,
                    fraction = 4,
                    message = "{validation.project.price.target.digits}") BigDecimal distributorPriceTarget,
            @DecimalMin(value = "0", message = "{validation.project.price.target.min}") @Digits(integer = 10,
                    fraction = 4, message = "{validation.project.price.target.digits}") BigDecimal retailPriceTarget) {
    }

    /**
     * The Samples card (MP-729). <b>Replacement semantics:</b> when the group is present, every component is written as
     * sent - a {@code null} or omitted component CLEARS its column.
     *
     * <p>
     * Each amount and its unit are set together or both {@code null} (checked by the service, backed by
     * {@code chk_project_sample_quantity_unit} / {@code chk_project_bulk_weight_unit}): send the unit as {@code null}
     * whenever its amount is empty. The sample quantity's unit must be a Count unit ({@code unit_type.code = COUNT})
     * and the bulk weight's a Weight unit ({@code WEIGHT}). Amounts mirror {@code NUMERIC(12,3)}: {@code 0} to
     * {@code 999999999.999}, at most three decimal places. A unit newly set must exist and be active.
     *
     * @param sampleQuantity the sample quantity, {@code null} to clear
     * @param sampleQuantityUnitId the sample quantity's unit id, {@code null} to clear
     * @param bulkWeight the bulk weight, {@code null} to clear
     * @param bulkWeightUnitId the bulk weight's unit id, {@code null} to clear
     * @since 1.0
     */
    public record SampleFields(
            @DecimalMin(value = "0", message = "{validation.project.sample.amount.min}") @Digits(integer = 9,
                    fraction = 3, message = "{validation.project.sample.amount.digits}") BigDecimal sampleQuantity,
            UUID sampleQuantityUnitId,
            @DecimalMin(value = "0", message = "{validation.project.sample.amount.min}") @Digits(integer = 9,
                    fraction = 3, message = "{validation.project.sample.amount.digits}") BigDecimal bulkWeight,
            UUID bulkWeightUnitId) {
    }
}

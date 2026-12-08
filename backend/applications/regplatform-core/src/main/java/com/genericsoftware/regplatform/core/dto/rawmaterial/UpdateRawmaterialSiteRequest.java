package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a RawmaterialSite.
 *
 * <p>
 * This record is deliberately mixed, and the split is one field wide. {@code siteId}, {@code rawmaterialCode},
 * {@code unitId}, {@code supplierCompanyId} and {@code currencyCode} keep the house partial-update contract
 * ({@code Optional}, applied through {@code ifPresent}, absent leaves the column unchanged). {@code pricePerUnit} alone
 * is a plain nullable component with replacement semantics: the value sent is the value stored.
 *
 * <p>
 * <b>Why the split (MP-656).</b> Jackson deserialises an omitted key and an explicit JSON {@code null} to the same
 * {@link Optional#empty()}, and {@code Optional.of(null)} throws, so an {@code Optional} component can be set but never
 * cleared. MP-656 makes a currency and a unit mandatory as soon as a price is present, which means a row that already
 * carries a price without them must be repairable — and one of its two repair paths is clearing the price. That was
 * impossible while the field was {@code Optional}, leaving the endpoint rejecting a row it gave the caller no way to
 * fix. A plain nullable component gives exactly the one behaviour the rule needs, without a new dependency or a new
 * Jackson module.
 *
 * <p>
 * Contract for {@code pricePerUnit}:
 *
 * <pre>
 * key omitted            column set to NULL
 * "pricePerUnit": null   column set to NULL
 * "pricePerUnit": 10     column set to 10
 * </pre>
 *
 * <p>
 * Contract for every other component, including {@code unitId} and {@code currencyCode}:
 *
 * <pre>
 * key omitted            column unchanged
 * "unitId": null         column unchanged
 * "unitId": "&lt;uuid&gt;"     column set to that UUID
 * </pre>
 *
 * <p>
 * A caller that intends to preserve an existing price must send it back; the sole client of this endpoint (the Sites
 * &amp; Suppliers row editor) always submits all five components on every save.
 *
 * <p>
 * <b>The unit and the currency are deliberately NOT clearable.</b> MP-656's repair path is "complete the pair, or clear
 * the price", so nothing in the ticket needs it, and the row editor's two {@code <Select>} controls offer no empty
 * option — a stored currency or unit cannot be un-picked in the UI. Widening them to replacement semantics would buy no
 * reachable capability and would cost one: a partial body, or a form that dropped a unit it could not render, would
 * silently wipe the stored value. The residual is that a row can keep a unit and a currency after its price is cleared,
 * with no API call that removes them; that state is harmless — the pricing rule keys off the price alone — and clearing
 * it would be a new contract, not this ticket's.
 *
 * <p>
 * <b>Price bounds.</b> {@code pricePerUnit} is stored in {@code rawmaterial_site.price_per_unit}, declared
 * {@code numeric(10,4)} — six digits before the decimal point and four after, so the representable range is
 * {@code 0.0000} to {@code 999999.9999}. The annotations below mirror that column exactly, so an out-of-range price
 * comes back as a localized 400 instead of a negative price silently persisting or a numeric-overflow 500. Zero is
 * accepted deliberately: a free sample is a real standard price.
 *
 * <p>
 * <b>Field shapes.</b> {@code rawmaterialCode} mirrors {@code rawmaterial_site.rawmaterial_code varchar(100)}, and
 * {@code currencyCode} mirrors {@code currency.code}: three letters, nothing else. Both constraints sit inside the
 * {@code Optional}, so they apply to a value that is present and say nothing about one that is absent. Without the
 * currency pattern a blank string is neither a currency nor caught by the pricing rule when no price is sent, and it
 * reaches {@code fk_rawmaterial_site_currency} as an opaque 500.
 *
 * @param siteId the site ID (partial update: absent leaves the column unchanged)
 * @param rawmaterialCode the raw material code for this site (partial update: absent leaves the column unchanged; at
 * most 100 characters when present)
 * @param pricePerUnit the price per unit (replacement: absent or null clears the column; when present, 0.0000 to
 * 999999.9999 with at most 4 decimal places)
 * @param unitId the unit ID (partial update: absent leaves the column unchanged; required on the merged row when
 * pricePerUnit is set, and must then be a unit of weight or volume — MP-656)
 * @param supplierCompanyId the supplier company ID (partial update: absent leaves the column unchanged; must reference
 * an existing company when present)
 * @param currencyCode the ISO 4217 currency code (partial update: absent leaves the column unchanged; required on the
 * merged row when pricePerUnit is set — MP-656; exactly three letters when present)
 * @since 1.0
 */
public record UpdateRawmaterialSiteRequest(Optional<UUID> siteId,

        Optional<@Size(max = 100, message = "{validation.rawmaterial.site.code.size}") String> rawmaterialCode,

        @DecimalMin(value = "0.0000", message = "{validation.rawmaterial.site.price.min}") @Digits(integer = 6,
                fraction = 4, message = "{validation.rawmaterial.site.price.digits}") BigDecimal pricePerUnit,

        Optional<UUID> unitId, Optional<UUID> supplierCompanyId,

        Optional<@Pattern(regexp = "^[A-Za-z]{3}$",
                message = "{validation.rawmaterial.site.currency.code.pattern}") String> currencyCode) {
}

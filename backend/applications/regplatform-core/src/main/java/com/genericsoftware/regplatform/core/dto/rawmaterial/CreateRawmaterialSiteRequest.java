package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a RawmaterialSite.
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
 * {@code currencyCode} mirrors {@code currency.code char-length 3}: three letters, nothing else. Without the pattern a
 * blank string is neither a currency nor caught by the pricing rule when no price is sent, and it reaches
 * {@code fk_rawmaterial_site_currency} as an opaque 500.
 *
 * @param siteId the site ID (required)
 * @param rawmaterialCode the raw material code for this site (optional; at most 100 characters)
 * @param pricePerUnit the price per unit (optional; 0.0000 to 999999.9999, at most 4 decimal places)
 * @param unitId the unit ID (required when pricePerUnit is set — MP-656; must be a unit of weight or volume when
 * pricePerUnit is set)
 * @param supplierCompanyId the supplier company ID (optional; must reference an existing company)
 * @param currencyCode the ISO 4217 currency code (required when pricePerUnit is set — MP-656, e.g. "EUR"; exactly three
 * letters when present)
 * @since 1.0
 */
public record CreateRawmaterialSiteRequest(
        @NotNull(message = "{validation.rawmaterial.site.site.id.not.null}") UUID siteId,

        @Size(max = 100, message = "{validation.rawmaterial.site.code.size}") String rawmaterialCode,

        @DecimalMin(value = "0.0000", message = "{validation.rawmaterial.site.price.min}") @Digits(integer = 6,
                fraction = 4, message = "{validation.rawmaterial.site.price.digits}") BigDecimal pricePerUnit,

        UUID unitId, UUID supplierCompanyId,

        @Pattern(regexp = "^[A-Za-z]{3}$",
                message = "{validation.rawmaterial.site.currency.code.pattern}") String currencyCode) {
}

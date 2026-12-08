package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer;

import com.genericsoftware.regplatform.core.validation.ValidDateRange;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating or setting the active price offer for a raw material site.
 *
 * @param currencyCode ISO 4217 currency code — applies to all packagings and brackets of this offer
 * @param priceUnitId unit in which the price is expressed (e.g. per kg, per L)
 * @param leadTimeDays delivery lead time in days (optional, &gt;= 0)
 * @param validFrom start date of offer validity (optional)
 * @param validTo end date of offer validity (optional)
 * @since 1.0
 */
@ValidDateRange
public record OfferCreateRequest(
        @NotNull(message = "{validation.offer.currency.required}") @Size(min = 3, max = 3,
                message = "{validation.offer.currency.size}") String currencyCode,

        @NotNull(message = "{validation.offer.price.unit.required}") UUID priceUnitId,

        @PositiveOrZero(message = "{validation.offer.lead.time.positive}") Integer leadTimeDays,

        LocalDate validFrom,

        LocalDate validTo) {
}

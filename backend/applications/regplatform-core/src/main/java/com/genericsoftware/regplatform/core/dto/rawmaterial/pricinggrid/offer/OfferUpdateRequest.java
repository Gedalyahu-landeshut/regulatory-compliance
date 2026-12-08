package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer;

import com.genericsoftware.regplatform.core.validation.ValidDateRange;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for partially updating a price offer.
 *
 * <p>
 * All fields are wrapped in {@link Optional} — only present fields are applied to the entity.
 *
 * @param currencyCode ISO 4217 currency code
 * @param priceUnitId unit entity identifier
 * @param leadTimeDays delivery lead time in days (&gt;= 0)
 * @param validFrom start of offer validity
 * @param validTo end of offer validity
 * @since 1.0
 */
@ValidDateRange
public record OfferUpdateRequest(Optional<String> currencyCode, Optional<UUID> priceUnitId,
        Optional<@PositiveOrZero(message = "{validation.offer.lead.time.positive}") Integer> leadTimeDays,
        Optional<LocalDate> validFrom, Optional<LocalDate> validTo) {
}

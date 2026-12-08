package com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a single price bracket.
 *
 * @param id the bracket identifier
 * @param packagingId the parent packaging identifier
 * @param qtyFrom lower bound (inclusive, auto-derived — read-only from user perspective)
 * @param qtyTo upper bound (null = no upper limit)
 * @param price unit price in the currency defined at the offer level
 * @param createdDate creation timestamp
 * @param modifiedDate last modification timestamp
 * @param createdBy creator username
 * @param modifiedBy last modifier username
 * @since 1.0
 */
public record BracketResponse(UUID id, UUID packagingId, BigDecimal qtyFrom, BigDecimal qtyTo, BigDecimal price,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}

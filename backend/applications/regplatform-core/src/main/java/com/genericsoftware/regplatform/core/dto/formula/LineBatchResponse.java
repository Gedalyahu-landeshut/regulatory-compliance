package com.genericsoftware.regplatform.core.dto.formula;

import java.util.UUID;

/**
 * The batch picked on a formula line (MP-690 AC20-AC23), resolved for display.
 *
 * <p>
 * The lot numbers are read from the batch itself, so a corrected batch number shows corrected. {@code siteId} lets the
 * client flag "lot from another site" (AC23) by comparing it with the formula's industrial site.
 *
 * @param id the batch id
 * @param supplierLotNo the supplier's lot number
 * @param internalLotNo the internal lot number
 * @param siteId the site holding the batch
 * @param statusId the batch status id
 * @param statusCode the batch status's stable code
 * @param statusLabel the batch status's label
 * @param statusColor the batch status's hex colour
 * @since 1.0
 */
public record LineBatchResponse(UUID id, String supplierLotNo, String internalLotNo, UUID siteId, UUID statusId,
        String statusCode, String statusLabel, String statusColor) {
}

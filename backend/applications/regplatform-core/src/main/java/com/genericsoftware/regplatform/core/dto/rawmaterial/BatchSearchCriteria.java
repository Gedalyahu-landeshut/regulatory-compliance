package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Search criteria for the raw material batches list endpoint (MP-604).
 *
 * <p>
 * {@code search} matches against both {@code supplierLotNo} and {@code internalLotNo}. There is deliberately no "show
 * expired" flag here: expired batches are always returned by the query — hiding them is a pure client display concern
 * handled by the frontend's {@code BatchView.isExpired}, not a server-side filter.
 *
 * @since 1.0
 */
public record BatchSearchCriteria(Optional<String> search, Optional<UUID> siteId, Optional<UUID> statusId) {

    /**
     * Criteria with every filter empty — matches every batch for the raw material.
     *
     * @return an empty criteria instance
     */
    public static BatchSearchCriteria empty() {
        return new BatchSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty());
    }
}

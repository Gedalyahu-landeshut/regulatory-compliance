package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for partially updating a {@code batch_status} reference data row (MP-647).
 *
 * <p>
 * Only custom (non-{@code standard}) rows may be updated; the service rejects any update targeting a standard row
 * before applying these fields, so {@code standard}/{@code system} are deliberately not exposed here — a custom row can
 * never become standard or system-managed through this endpoint.
 *
 * <p>
 * Each field follows the codebase-wide partial-update contract: an omitted key and an explicit {@code null} are both
 * observed as {@link Optional#empty()} and leave the field unchanged. There is no way to clear {@code color} through
 * this endpoint since it is {@code NOT NULL} in the database.
 *
 * @since 1.0
 */
public record UpdateBatchStatusRequest(Optional<String> code, Optional<String> label, Optional<String> color,
        Optional<Boolean> active) {
}

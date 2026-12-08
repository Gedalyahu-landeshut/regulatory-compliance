package com.genericsoftware.regplatform.core.domain.rawmaterial;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum representing the status of raw material documents.
 *
 * <p>
 * Status is automatically calculated based on the expiration date:
 * </p>
 * <ul>
 * <li>ACTIVE: Document is valid and not expiring soon</li>
 * <li>EXPIRED: Document has passed its expiration date</li>
 * <li>EXPIRING_SOON: Document will expire within 30 days</li>
 * <li>MISSING: Document was requested but not yet uploaded</li>
 * </ul>
 *
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public enum DocumentStatus {
    ACTIVE("Document is active and valid"),
    EXPIRED("Document has expired"),
    EXPIRING_SOON("Document will expire within 30 days"),
    MISSING("Document was requested but not yet uploaded");

    private final String description;
}

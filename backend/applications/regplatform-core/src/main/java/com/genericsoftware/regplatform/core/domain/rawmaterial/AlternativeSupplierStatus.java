package com.genericsoftware.regplatform.core.domain.rawmaterial;

/**
 * Enum representing the status of an alternative supplier for a raw material.
 *
 * <p>
 * Alternative suppliers can be marked as active or inactive to control availability for use.
 *
 * @since 5.1
 */
public enum AlternativeSupplierStatus {
    /**
     * Supplier is active and available for use.
     */
    ACTIVE,

    /**
     * Supplier is inactive and not available for use.
     */
    INACTIVE
}

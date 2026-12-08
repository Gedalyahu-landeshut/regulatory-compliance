package com.genericsoftware.regplatform.core.domain.inventory.substance;

/**
 * Enumeration of regulatory restriction types for cosmetic substances.
 *
 * <p>
 * Defines the types of restrictions that can be applied to substances in different regulatory jurisdictions.
 *
 * @since 1.0
 */
public enum SubstanceRestrictionType {
    LISTED("LISTED"),
    UNLISTED("UNLISTED"),
    REGULATED("REGULATED"),
    FORBIDDEN("FORBIDDEN"),
    AUTHORIZED("AUTHORIZED"),
    IN_PROGRESS("IN PROGRESS"),
    CONTACT_MANUFACTURER("CONTACT MANUFACTURER"),
    NON_REGISTERED("NON REGISTERED"),
    UNDER_DISCUSSION("UNDER DISCUSSION"),
    RECOMMENDED("RECOMMENDED"),
    WAITING("WAITING");

    private final String label;

    SubstanceRestrictionType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}

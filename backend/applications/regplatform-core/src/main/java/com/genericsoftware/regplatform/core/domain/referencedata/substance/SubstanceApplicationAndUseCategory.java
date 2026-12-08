package com.genericsoftware.regplatform.core.domain.referencedata.substance;

/**
 * Enumeration of application categories for cosmetic substances.
 *
 * <p>
 * Categorizes different types of substanceApplicationsAndUses and uses in cosmetic regulation. Used to organize and
 * filter application reference data.
 *
 * @since 1.0
 */
// TODO AOI rename to SubstanceApplicationAndUseCategory
public enum SubstanceApplicationAndUseCategory {
    /**
     * Product form category (e.g., rinse-off, leave-on, oral care).
     */
    PRODUCT_FORM,

    /**
     * Target area category (e.g., lips, eyes, face, body, hair).
     */
    TARGET_AREA,

    /**
     * Age group category (e.g., children under 3, children 3-12, all ages).
     */
    AGE_GROUP,

    /**
     * Other miscellaneous application categories.
     */
    OTHER
}

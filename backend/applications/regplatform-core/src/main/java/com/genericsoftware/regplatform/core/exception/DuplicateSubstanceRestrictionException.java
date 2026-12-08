package com.genericsoftware.regplatform.core.exception;

import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.DuplicateRestrictionDetail;

import java.util.List;

import lombok.Getter;

/**
 * Exception thrown when attempting to create or update a substance restriction that duplicates an existing one.
 *
 * <p>
 * Typically mapped to HTTP 409 Conflict responses. Includes detailed information about ALL duplicate restrictions found
 * to help the UI identify conflicts.
 *
 * <p>
 * Example:
 *
 * <pre>
 * List&lt;DuplicateRestrictionDetail&gt; duplicates = findDuplicates(...);
 * throw new DuplicateSubstanceRestrictionException("exception.duplicate.restriction", duplicates, duplicates.size());
 * </pre>
 *
 * @see BaseException
 * @see DuplicateRestrictionDetail
 * @since 1.3
 */
@Getter
public class DuplicateSubstanceRestrictionException extends BaseException {

    /**
     * -- GETTER -- Returns the list of duplicate restriction details.
     *
     * @return immutable list of duplicate restrictions (never null, may be empty)
     */
    private final List<DuplicateRestrictionDetail> duplicateRestrictions;

    /**
     * Constructs a DuplicateSubstanceRestrictionException with message key, duplicate restrictions, and parameters.
     *
     * <p>
     * The duplicateRestrictions list contains detailed information about ALL duplicate restrictions found, including
     * IDs and all non-audit fields. This information will be included in the error response to help the UI identify
     * which restrictions are duplicated.
     *
     * @param messageKey the i18n message key (e.g., "exception.duplicate.restriction")
     * @param duplicateRestrictions list of all duplicate restriction details
     * @param parameters values to format into the message {0}, {1}, etc. (typically the duplicate count)
     */
    public DuplicateSubstanceRestrictionException(String messageKey,
            List<DuplicateRestrictionDetail> duplicateRestrictions, Object... parameters) {
        super(messageKey, parameters);
        this.duplicateRestrictions = duplicateRestrictions != null ? duplicateRestrictions : List.of();
    }

    /**
     * Checks if this exception contains duplicate restriction details.
     *
     * @return true if duplicate restrictions are available and not empty
     */
    public boolean hasDuplicateRestrictions() {
        return duplicateRestrictions != null && !duplicateRestrictions.isEmpty();
    }

    /**
     * Returns the count of duplicate restrictions.
     *
     * @return number of duplicate restrictions found
     */
    public int getDuplicateCount() {
        return duplicateRestrictions != null ? duplicateRestrictions.size() : 0;
    }
}

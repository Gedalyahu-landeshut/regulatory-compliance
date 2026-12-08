package com.genericsoftware.regplatform.core.util;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Inspects a {@link DataIntegrityViolationException} for the database constraint that fired.
 *
 * <p>
 * A service that translates an integrity violation into a business exception must only do so for the constraint it has
 * a message for: translating <em>every</em> violation would report a foreign-key or CHECK failure as, say, a duplicate
 * name. Matching on the constraint name keeps the catch narrow - anything else propagates unchanged.
 *
 * @since 1.0
 */
public final class ConstraintViolations {

    private ConstraintViolations() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Tells whether the violation was raised by the named constraint.
     *
     * <p>
     * The comparison ignores case, because databases differ in how they report an unquoted identifier.
     *
     * @param ex the integrity violation
     * @param constraintName the constraint to look for, e.g. {@code uq_equipment_site_name}
     * @return {@code true} when a Hibernate constraint violation in the cause chain names that constraint
     */
    public static boolean isViolationOf(DataIntegrityViolationException ex, String constraintName) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && constraintName.equalsIgnoreCase(violation.getConstraintName())) {
                return true;
            }
            if (cause.getCause() == cause) {
                return false;
            }
        }
        return false;
    }
}

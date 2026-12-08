package com.genericsoftware.regplatform.core.exception;

import jakarta.validation.ConstraintViolation;
import java.util.Set;

/**
 * Exception thrown when validation fails for requests.
 *
 * <p>
 * Uses messageKey-based architecture for i18n support.
 */
public class ValidationException extends BaseException {

    private final Set<? extends ConstraintViolation<?>> constraintViolations;

    /**
     * Constructs a ValidationException with message key.
     *
     * @param messageKey the i18n message key (e.g., "error.validation.failed")
     */
    public ValidationException(String messageKey) {
        super(messageKey);
        this.constraintViolations = null;
    }

    /**
     * Constructs a ValidationException with message key and constraint violations.
     *
     * @param messageKey the i18n message key
     * @param constraintViolations the set of constraint violations
     */
    public ValidationException(String messageKey, Set<? extends ConstraintViolation<?>> constraintViolations) {
        super(messageKey);
        this.constraintViolations = constraintViolations;
    }

    /**
     * Constructs a ValidationException with message key and cause.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     */
    public ValidationException(String messageKey, Throwable cause) {
        super(messageKey, cause);
        this.constraintViolations = null;
    }

    public Set<? extends ConstraintViolation<?>> getConstraintViolations() {
        return constraintViolations;
    }
}

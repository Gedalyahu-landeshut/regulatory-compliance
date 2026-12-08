package com.genericsoftware.regplatform.core.exception;

/**
 * Exception thrown when attempting to create a resource that already exists.
 *
 * <p>
 * Typically mapped to HTTP 409 Conflict responses.
 *
 * <p>
 * Example:
 *
 * <pre>
 * throw new DuplicateResourceException("exception.substance.duplicate", substanceName);
 * throw new DuplicateResourceException("exception.duplicate.product.type.name", productTypeName);
 * throw new DuplicateResourceException("exception.duplicate.commercial.name", commercialName);
 * </pre>
 *
 * @see BaseException
 * @since 1.0
 */
public class DuplicateResourceException extends BaseException {

    /**
     * Constructs a DuplicateResourceException with message key and parameters.
     *
     * @param messageKey the i18n message key (e.g., "exception.duplicate.product.type.name")
     * @param parameters values to format into the message {0}, {1}, etc.
     */
    public DuplicateResourceException(String messageKey, Object... parameters) {
        super(messageKey, parameters);
    }

    /**
     * Constructs a DuplicateResourceException with message key, cause, and parameters.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     * @param parameters values to format into the message
     */
    public DuplicateResourceException(String messageKey, Throwable cause, Object... parameters) {
        super(messageKey, cause, parameters);
    }

    /**
     * Backwards-compatible constructor for legacy code.
     *
     * @param message the message (used as messageKey)
     */
    @Deprecated
    public DuplicateResourceException(String message) {
        super(message);
    }
}
